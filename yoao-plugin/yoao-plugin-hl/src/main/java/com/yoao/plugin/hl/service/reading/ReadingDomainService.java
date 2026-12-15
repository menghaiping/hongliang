package com.yoao.plugin.hl.service.reading;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.*;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.reading.*;
import com.yoao.plugin.hl.entity.reading.Reading;
import com.yoao.plugin.hl.entity.reading.ReadingManuscript;
import com.yoao.plugin.hl.mapper.reading.ReadingManuscriptMapper;
import com.yoao.plugin.hl.mapper.reading.ReadingMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.reading.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReadingDomainService {

    @Autowired
    private ReadingMapper readingMapper;

    @Autowired
    private ReadingManuscriptMapper readingManuscriptMapper;

    @Autowired
    private SystemCacheService systemCacheService;

    @Autowired
    private ReadingAnalysisDomainService readingAnalysisDomainService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 异步线程池（见 AsyncConfig#taskExecutor）
     */
    @Autowired
    @Qualifier("taskExecutor")
    private Executor taskExecutor;

    /**
     * 重新解析防抖缓存时间(秒) 5分钟
     */
    private static final long REPARSE_DEBOUNCE_SECONDS = 5 * 60L;

    public PageResult<ReadingView> page(ReadingPageRequest request) {
        Page<ReadingView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<ReadingView> result = readingMapper.page(page, buildPageWrapper(request));
        result.getRecords().forEach(item -> {
            item.setReadFileTypeName(systemCacheService.getDictNameByCode(item.getReadFileType()));
        });
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    /**
     * 朗读明细分页查询
     */
    public PageResult<ReadingDetailView> readingDetailPage(ReadingDetailPageRequest request) {
        if (request.getStartTimeLong() != null) {
            request.setStartDate(DateUtil.timestampToLocalDate(request.getStartTimeLong()));
        }
        if (request.getEndTimeLong() != null) {
            request.setEndDate(DateUtil.timestampToLocalDate(request.getEndTimeLong()));
        }
        Page<ReadingDetailView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<ReadingDetailView> result = readingMapper.readingDetailPage(page, request);
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    /**
     * 朗读明细导出
     */
    public List<ReadingDetailView> readingDetailList(ReadingDetailPageRequest request) {
        if (request.getStartTimeLong() != null) {
            request.setStartDate(DateUtil.timestampToLocalDate(request.getStartTimeLong()));
        }
        if (request.getEndTimeLong() != null) {
            request.setEndDate(DateUtil.timestampToLocalDate(request.getEndTimeLong()));
        }
        return readingMapper.readingDetailList(request);
    }

    @Transactional
    public Boolean miniCreate(ReadingSaveRequest request, String customerCode, Long userId) {
        Reading entity = new Reading();
        BeanUtils.copyProperties(request, entity);
        entity.setCode(CodeGenerator.READING_CODE.getCode());
        entity.setIsShow(CommonConstant.YES);
        entity.setReviewStatus(CommonConstant.READ_AUDIO_AUDIT_STATUS_WAIT);
        entity.setTotalViewNum(0L);
        entity.setCustomerUserCode(customerCode);
        entity.setCustomerUserId(userId);
        entity.setCreateBy(userId);
        entity.setCreateTime(LocalDateTime.now());
        //查询稿件信息，保存当时的稿件内容
        ReadingManuscript manuscript = getReadingManuscriptInfo(request.getManuscriptCode());
        entity.setManuscriptTitle(manuscript.getTitle());
        entity.setManuscriptContent(manuscript.getContent());
        readingMapper.insert(entity);
        //增加稿件朗读统计数
        addManuscriptReadingTimes(request.getManuscriptCode());
        //注册事务提交后的回调，确保数据持久化后再执行异步任务
        final String readingCode = entity.getCode();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                CompletableFuture.runAsync(() -> autoReview(readingCode, userId), taskExecutor);
            }
        });
        return Boolean.TRUE;
    }

    /**
     * 异步执行音频解析与敏感词审核
     */
    private void autoReview(String readingCode, Long userId) {
        try {
            Reading entity = requireByCode(readingCode);
            CheckReadingView checkResult = readingAnalysisDomainService.checkSensitiveWords(entity);
            updateReviewStatus(readingCode, checkResult, userId);
        } catch (Exception e) {
            log.error("音频解析敏感词审核失败，code={}", readingCode, e);
        }
    }

    /**
     * 根据敏感词检测结果更新审核状态
     * 审核规则：
     * 1. 解析不成功 -> 待审核
     * 2. 解析成功但未识别到文本 -> 待审核
     * 3. 解析成功且识别到文本，命中敏感词 -> 审核不通过（隐藏）
     * 4. 解析成功且识别到文本，未命中敏感词 -> 审核通过
     */
    private void updateReviewStatus(String code, CheckReadingView checkResult, Long userId) {
        Reading entity = readingMapper.selectOne(new LambdaQueryWrapper<Reading>().eq(Reading::getCode, code));
        //音频删除直接返回
        if (Objects.isNull(entity)) {
            return;
        }
        //音频审核通过直接返回
        if (CommonConstant.READ_AUDIO_AUDIT_STATUS_PASS.equals(entity.getReviewStatus())) {
            return;
        }

        LambdaUpdateWrapper<Reading> updateWrapper = new LambdaUpdateWrapper<>();

        // 1. 解析不成功，保持待审核
        if (checkResult == null || !Boolean.TRUE.equals(checkResult.getIsSuccess())) {
            setWaitReview(updateWrapper, "音频解析失败，无法自动审核");
        }
        // 2. 解析成功但未识别到文本，保持待审核
        else if (StringUtils.isBlank(checkResult.getResult())) {
            setWaitReview(updateWrapper, "音频解析成功但未识别到文本内容");
        }
        // 3. 命中敏感词：审核不通过并隐藏
        else if (Objects.nonNull(checkResult.getSensitiveResult()) && Boolean.TRUE.equals(checkResult.getSensitiveResult().getSensitive())) {
            log.info("敏感词命中结果：{}", checkResult.getSensitiveResult().getReason());
            updateWrapper.set(Reading::getIsShow, CommonConstant.NO);
            updateWrapper.set(Reading::getReviewStatus, CommonConstant.READ_AUDIO_AUDIT_STATUS_REJECT);
            updateWrapper.set(Reading::getReviewReason, checkResult.getSensitiveResult().getReason());
        }
        // 4. 未命中敏感词：审核通过，清空原因字段
        else {
            updateWrapper.set(Reading::getReviewStatus, CommonConstant.READ_AUDIO_AUDIT_STATUS_PASS);
            updateWrapper.set(Reading::getReviewReason, null);
        }

        updateWrapper.set(Reading::getUpdateBy, userId);
        updateWrapper.set(Reading::getUpdateTime, LocalDateTime.now());
        updateWrapper.eq(Reading::getCode, code);
        readingMapper.update(updateWrapper);
    }

    /**
     * 设置为待审核状态并记录原因
     */
    private void setWaitReview(LambdaUpdateWrapper<Reading> updateWrapper, String reason) {
        updateWrapper.set(Reading::getReviewStatus, CommonConstant.READ_AUDIO_AUDIT_STATUS_WAIT);
        updateWrapper.set(Reading::getReviewReason, reason);
        log.info("音频审核：{}，已设置为待审核状态", reason);
    }


    private ReadingManuscript getReadingManuscriptInfo(String manuscriptCode) {
        ReadingManuscript readingManuscript = readingManuscriptMapper.selectByCode(manuscriptCode);
        if (Objects.isNull(readingManuscript) || !CommonConstant.COMMON_STATUS_ENABLED.equals(readingManuscript.getStatus())) {
            throw new BizException("朗读稿件不存在或已停用");
        }
        return readingManuscript;
    }

    private void addManuscriptReadingTimes(String manuscriptCode) {
        ReadingManuscript readingManuscript = readingManuscriptMapper.selectByCode(manuscriptCode);
        if (Objects.nonNull(readingManuscript)) {
            LambdaUpdateWrapper<ReadingManuscript> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.setSql("reading_times = reading_times + 1");
            updateWrapper.eq(ReadingManuscript::getCode, manuscriptCode);
            readingManuscriptMapper.update(updateWrapper);
        }
    }

    @Transactional
    public Boolean updateIsShow(ReadingUpdateIsShowRequest request, Long userId) {
        LambdaUpdateWrapper<Reading> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Reading::getIsShow, request.getIsShow());
        updateWrapper.set(Reading::getUpdateBy, userId);
        updateWrapper.set(Reading::getUpdateTime, LocalDateTime.now());
        updateWrapper.eq(Reading::getCode, request.getCode());
        readingMapper.update(updateWrapper);
        return Boolean.TRUE;
    }

    /**
     * 人工审核朗读音频
     */
    @Transactional
    public Boolean review(ReadingReviewRequest request, Long userId) {
        List<String> codes = request.getCodes();

        // 校验：审核不通过时，原因必填
        validateRejectReason(request);

        // 查询审核通过的数量
        long passedCount = readingMapper.selectCount(new LambdaQueryWrapper<Reading>()
                .in(Reading::getCode, codes)
                .eq(Reading::getReviewStatus, CommonConstant.READ_AUDIO_AUDIT_STATUS_PASS));
        if (passedCount > 0) {
            throw new BizException("已审核通过的朗读音频不能再次审核");
        }

        // 审核通过时：如果填写了原因则更新，否则置为null；审核不通过时：使用填写的原因
        String reviewReason = CommonConstant.READ_AUDIO_AUDIT_STATUS_PASS.equals(request.getReviewStatus())
                ? (StringUtils.isNotBlank(request.getReviewReason()) ? request.getReviewReason() : null)
                : request.getReviewReason();
        String isShow = CommonConstant.READ_AUDIO_AUDIT_STATUS_PASS.equals(request.getReviewStatus())
                ? CommonConstant.YES : CommonConstant.NO;
        LambdaUpdateWrapper<Reading> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Reading::getReviewStatus, request.getReviewStatus());
        updateWrapper.set(Reading::getReviewReason, reviewReason);
        updateWrapper.set(Reading::getIsShow, isShow);
        updateWrapper.set(Reading::getUpdateBy, userId);
        updateWrapper.set(Reading::getUpdateTime, LocalDateTime.now());
        updateWrapper.in(Reading::getCode, codes);
        int size = readingMapper.update(updateWrapper);

        log.info("批量审核朗读音频完成，数量={}, 新状态={}, reason={}",
                size, request.getReviewStatus(), reviewReason);

        return Boolean.TRUE;
    }

    /**
     * 校验审核不通过时的原因
     */
    private void validateRejectReason(ReadingReviewRequest request) {
        if (CommonConstant.READ_AUDIO_AUDIT_STATUS_REJECT.equals(request.getReviewStatus())) {
            if (StringUtils.isBlank(request.getReviewReason())) {
                throw new BizException("审核不通过时必须填写审核原因");
            }
        }
    }


    private Reading requireByCode(String code) {
        Reading entity = readingMapper.selectOne(new LambdaQueryWrapper<Reading>().eq(Reading::getCode, code));
        if (entity == null) {
            throw new BizException("朗读音频不存在");
        }
        return entity;
    }

    @Transactional
    public Boolean delete(CodeListRequest request, Long userId) {
        LambdaUpdateWrapper<Reading> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Reading::getDeleted, 1);
        updateWrapper.set(Reading::getUpdateBy, userId);
        updateWrapper.set(Reading::getUpdateTime, LocalDateTime.now());
        updateWrapper.in(Reading::getCode, request.getCodes());
        readingMapper.update(updateWrapper);
        return Boolean.TRUE;
    }

    /**
     * 我的朗读音频删除-小程序
     */
    @Transactional
    public Boolean miniDelete(CodeRequest request, String customerCode, Long userId) {
        Reading entity = readingMapper.selectOne(new LambdaQueryWrapper<Reading>()
                .eq(Reading::getCode, request.getCode())
                .eq(Reading::getCustomerUserCode, customerCode));
        if (Objects.isNull(entity)) {
            throw new BizException("朗读音频不存在");
        }
        LambdaUpdateWrapper<Reading> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Reading::getDeleted, 1);
        updateWrapper.set(Reading::getUpdateBy, userId);
        updateWrapper.set(Reading::getUpdateTime, LocalDateTime.now());
        updateWrapper.eq(Reading::getCode, request.getCode());
        readingMapper.update(updateWrapper);
        return Boolean.TRUE;
    }

    private ReadingPageRequest buildPageWrapper(ReadingPageRequest request) {
        request.setCreateTimeStart(DateUtil.startOfDay(DateUtil.timestampToLocalDateTime(request.getCreateTimeStartTimeStamp())));
        request.setCreateTimeEnd(DateUtil.endOfDay(DateUtil.timestampToLocalDateTime(request.getCreateTimeEndTimeStamp())));
        return request;
    }

    public List<MiniReadingView> miniPage(PageRequest request) {
        Page<MiniReadingView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<MiniReadingView> result = readingMapper.miniPage(page, request);
        return result.getRecords();
    }

    @Transactional
    public Boolean miniAddViewNum(CodeRequest req) {
        LambdaUpdateWrapper<Reading> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.setSql("total_view_num = total_view_num + 1");
        updateWrapper.eq(Reading::getCode, req.getCode());
        readingMapper.update(updateWrapper);
        return Boolean.TRUE;
    }

    /**
     * 重新解析朗读音频
     */
    @Transactional
    public Boolean reparse(String code, Long userId) {

        Reading entity = requireByCode(code);

        // 只有非审核成功的状态才能重新解析
        if (CommonConstant.READ_AUDIO_AUDIT_STATUS_PASS.equals(entity.getReviewStatus())) {
            throw new BizException("审核通过的朗读音频不能重新解析");
        }

        // 检查是否在防抖时间内
        String cacheKey = "reading:reparse:" + code;
        Boolean isProcessing = redisTemplate.hasKey(cacheKey);
        if (Boolean.TRUE.equals(isProcessing)) {
            throw new BizException("音频正在解析中，请稍后再试");
        }

        log.info("开始重新解析朗读音频，code={}, 当前状态={}", code, entity.getReviewStatus());

        // 设置防抖缓存(5分钟)
        redisTemplate.opsForValue().set(cacheKey, "1", REPARSE_DEBOUNCE_SECONDS, TimeUnit.SECONDS);

        CompletableFuture.runAsync(() -> {
            try {
                autoReview(code, userId);
                log.info("朗读音频重新解析完成，code={}", code);
            } catch (Exception e) {
                log.error("朗读音频重新解析失败，code={}", code, e);
            } finally {
                // 异步任务完成后清空缓存，允许再次点击
                redisTemplate.delete(cacheKey);
            }
        }, taskExecutor);


        return Boolean.TRUE;
    }

    /**
     * 我的朗读音频-小程序
     */
    public PageResult<MiniMyReadingView> miniMyReading(MiniMyReadingRequest request) {
        Page<MiniMyReadingView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<MiniMyReadingView> result = readingMapper.miniMyReading(page, request);
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    /**
     * 朗读音频统计
     */
    public List<ReadingStatisticsView> readingStatistics() {
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = LocalDateTime.of(today.minusWeeks(24).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)), LocalTime.MIN);
        
        List<ReadingStatisticsView> respList = initHalfYearWeekReadingInfo(startTime);
        
        List<ReadingStatisticsView> readingTerminalDtoList = readingMapper.readingStatistics(startTime);
        
        if (CollectionUtils.isNotEmpty(readingTerminalDtoList)) {
            Map<String, ReadingStatisticsView> terminalCountMap = readingTerminalDtoList.stream()
                .collect(Collectors.toMap(ReadingStatisticsView::getXAxisName, dto -> dto));
            
            respList.forEach(resp -> {
                if (terminalCountMap.containsKey(resp.getXAxisName())) {
                    ReadingStatisticsView dto = terminalCountMap.get(resp.getXAxisName());
                    resp.setAllCount(dto.getAllCount());
                    resp.setDurationHours(dto.getDurationHours());
                } else {
                    resp.setAllCount(0);
                    resp.setDurationHours(BigDecimal.ZERO);
                }
            });
        }
        
        return respList;
    }
    
    private List<ReadingStatisticsView> initHalfYearWeekReadingInfo(LocalDateTime startTime) {
        List<ReadingStatisticsView> respList = new ArrayList<>();
        LocalDate currentDate = startTime.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endDate = LocalDate.now();
        
        while (!currentDate.isAfter(endDate)) {
            ReadingStatisticsView view = new ReadingStatisticsView();
            LocalDate weekStart = currentDate;
            LocalDate weekEnd = currentDate.plusDays(6);
            view.setXAxisName(String.format("%04d年%02d月%02d日-%04d年%02d月%02d日",
                weekStart.getYear(), weekStart.getMonthValue(), weekStart.getDayOfMonth(),
                weekEnd.getYear(), weekEnd.getMonthValue(), weekEnd.getDayOfMonth()));
            view.setAllCount(0);
            view.setDurationHours(BigDecimal.ZERO);
            respList.add(view);
            currentDate = currentDate.plusWeeks(1);
        }
        
        return respList;
    }
}
