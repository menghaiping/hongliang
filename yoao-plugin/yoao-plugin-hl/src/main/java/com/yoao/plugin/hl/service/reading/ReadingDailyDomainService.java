package com.yoao.plugin.hl.service.reading;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.reading.*;
import com.yoao.plugin.hl.entity.reading.ReadingDaily;
import com.yoao.plugin.hl.entity.reading.ReadingDailyManuscript;
import com.yoao.plugin.hl.mapper.reading.ReadingDailyManuscriptMapper;
import com.yoao.plugin.hl.mapper.reading.ReadingDailyMapper;
import com.yoao.plugin.hl.mapper.reading.ReadingMapper;
import com.yoao.plugin.hl.vo.reading.MiniReadingDailyManuscriptView;
import com.yoao.plugin.hl.vo.reading.ReadingDailyManuscriptView;
import com.yoao.plugin.hl.vo.reading.ReadingDailyView;
import com.yoao.plugin.hl.vo.reading.ReadingLastReadingUserView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReadingDailyDomainService {

    @Autowired
    private ReadingDailyMapper readingDailyMapper;

    @Autowired
    private ReadingDailyManuscriptMapper readingDailyManuscriptMapper;

    @Autowired
    private ReadingMapper readingMapper;


    public PageResult<ReadingDailyView> page(ReadingDailyPageRequest request) {
        Page<ReadingDailyView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<ReadingDailyView> result = readingDailyMapper.page(page, buildPageWrapper(request));
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), getView(result.getRecords()));
    }

    public List<ReadingDailyView> getView(List<ReadingDailyView> views) {
        if (CollectionUtils.isEmpty(views)) {
            return Collections.emptyList();
        }
        List<String> codeList = views.stream().map(ReadingDailyView::getCode).collect(Collectors.toList());
        //查询日期关联稿件
        Map<String, List<ReadingDailyManuscriptView>> map = getReadingDailyManuscriptMap(codeList);
        views.forEach(view -> view.setManuscriptList(map.getOrDefault(view.getCode(), Collections.emptyList())));
        return views;
    }

    private Map<String, List<ReadingDailyManuscriptView>> getReadingDailyManuscriptMap(List<String> codeList) {
        if (CollectionUtils.isEmpty(codeList)) {
            return Collections.emptyMap();
        }

        List<ReadingDailyManuscriptView> listView = readingDailyManuscriptMapper.getReadingDailyManuscript(codeList);

        if (CollectionUtils.isEmpty(listView)) {
            return Collections.emptyMap();
        }

        return listView.stream()
                .collect(Collectors.groupingBy(
                        ReadingDailyManuscriptView::getDailyCode,
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparingInt(ReadingDailyManuscriptView::getSort))
                                        .collect(Collectors.toList())
                        )
                ));
    }

    public ReadingDailyView detail(ReadingDailyKeyRequest request) {
        ReadingDaily entity = requireById(request.getId());
        ReadingDailyView view = new ReadingDailyView();
        BeanUtils.copyProperties(entity, view);
        Map<String, List<ReadingDailyManuscriptView>> map = getReadingDailyManuscriptMap(Collections.singletonList(entity.getCode()));
        view.setManuscriptList(map.getOrDefault(view.getCode(), Collections.emptyList()));
        return view;
    }

    @Transactional
    public Boolean create(ReadingDailySaveRequest request, Long userId) {
        buildReq(request);
        //判断日期是否已经存在
        validateDailyNotExists(null, request.getDayDate());
        ReadingDaily entity = new ReadingDaily();
        BeanUtils.copyProperties(request, entity);
        entity.setCode(CodeGenerator.READING_DAILY_CODE.getCode());
        entity.setCreateBy(userId);
        entity.setCreateTime(LocalDateTime.now());
        entity.setStatus(CommonConstant.COMMON_STATUS_ENABLED);
        readingDailyMapper.insert(entity);
        //保存关联稿件信息
        saveReadingDailyManuscript(entity.getCode(), request.getManuscriptList(), userId);
        return Boolean.TRUE;
    }

    private void buildReq(ReadingDailySaveRequest request) {
        request.setDayDate(DateUtil.timestampToLocalDate(request.getDayDateTimestamp()));
    }


    private void validateDailyNotExists(Long id, LocalDate dayDate) {
        LambdaQueryWrapper<ReadingDaily> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ne(Objects.nonNull(id), ReadingDaily::getId, id);
        queryWrapper.eq(ReadingDaily::getDayDate, dayDate);
        queryWrapper.eq(ReadingDaily::getDeleted, 0);
        if (readingDailyMapper.selectCount(queryWrapper) > 0) {
            throw new BizException("能量朗读每日一读已存在");
        }
    }

    private void saveReadingDailyManuscript(String dailyCode, List<ReadingDailyManuscriptSaveRequest> manuscriptList, Long userId) {
        Map<String, ReadingDailyManuscriptSaveRequest> distinctMap = manuscriptList.stream()
                .sorted(Comparator.comparing(
                        ReadingDailyManuscriptSaveRequest::getSort,
                        Comparator.nullsLast(Integer::compareTo)
                ))
                .collect(Collectors.toMap(
                        ReadingDailyManuscriptSaveRequest::getManuscriptCode,
                        Function.identity(),
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));

        List<ReadingDailyManuscript> list = new ArrayList<>();
        int sort = 1;
        for (ReadingDailyManuscriptSaveRequest request : distinctMap.values()) {
            ReadingDailyManuscript entity = new ReadingDailyManuscript();
            BeanUtils.copyProperties(request, entity);
            entity.setDailyCode(dailyCode);
            entity.setCreateBy(userId);
            entity.setCreateTime(LocalDateTime.now());
            entity.setSort(sort++);
            list.add(entity);
        }
        readingDailyManuscriptMapper.insertBatch(list);
    }

    @Transactional
    public Boolean update(ReadingDailySaveRequest request, Long userId) {
        buildReq(request);
        if (Objects.isNull(request.getId())) {
            throw new BizException("能量朗读每日一读ID不能为空");
        }
        //判断日期是否已经存在
        validateDailyNotExists(request.getId(), request.getDayDate());
        ReadingDaily entity = requireById(request.getId());
        BeanUtils.copyProperties(request, entity, "id");
        entity.setUpdateBy(userId);
        entity.setUpdateTime(LocalDateTime.now());
        //删除稿件
        deleteReadingDailyManuscript(Collections.singletonList(entity.getCode()), userId);
        //保存关联稿件信息
        saveReadingDailyManuscript(entity.getCode(), request.getManuscriptList(), userId);

        readingDailyMapper.updateById(entity);
        return Boolean.TRUE;
    }

    private void deleteReadingDailyManuscript(List<String> codeList, Long userId) {
        LambdaUpdateWrapper<ReadingDailyManuscript> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ReadingDailyManuscript::getDeleted, 1);
        updateWrapper.set(ReadingDailyManuscript::getUpdateBy, userId);
        updateWrapper.set(ReadingDailyManuscript::getUpdateTime, LocalDateTime.now());
        updateWrapper.in(ReadingDailyManuscript::getDailyCode, codeList);
        readingDailyManuscriptMapper.update(updateWrapper);
    }

    @Transactional
    public Boolean delete(CodeListRequest request, Long userId) {
        LambdaUpdateWrapper<ReadingDaily> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ReadingDaily::getDeleted, 1);
        updateWrapper.set(ReadingDaily::getUpdateBy, userId);
        updateWrapper.set(ReadingDaily::getUpdateTime, LocalDateTime.now());
        updateWrapper.in(ReadingDaily::getCode, request.getCodes());
        readingDailyMapper.update(updateWrapper);
        //删除稿件
        deleteReadingDailyManuscript(request.getCodes(), userId);
        return Boolean.TRUE;
    }

    private ReadingDailyPageRequest buildPageWrapper(ReadingDailyPageRequest request) {
        request.setDayDate(DateUtil.timestampToLocalDate(request.getDayDateTimestamp()));
        return request;
    }

    private ReadingDaily requireById(Long id) {
        ReadingDaily entity = readingDailyMapper.selectById(id);
        if (entity == null) {
            throw new BizException("能量朗读每日一读不存在");
        }
        return entity;
    }


    @Transactional
    public Boolean updateStatus(ReadingDailyUpdateStatusRequest request, Long userId) {
        LambdaUpdateWrapper<ReadingDaily> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ReadingDaily::getStatus, request.getStatus());
        updateWrapper.set(ReadingDaily::getUpdateBy, userId);
        updateWrapper.set(ReadingDaily::getUpdateTime, LocalDateTime.now());
        updateWrapper.eq(ReadingDaily::getId, request.getId());
        readingDailyMapper.update(updateWrapper);
        return Boolean.TRUE;
    }

    public List<MiniReadingDailyManuscriptView> miniGetDailyManuscriptPage(MiniDailyManuscriptPageRequest request) {
        request.setDayDate(DateUtil.timestampToLocalDate(request.getDayDateTimestamp()));
        Page<MiniReadingDailyManuscriptView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<MiniReadingDailyManuscriptView> result = readingDailyMapper.miniGetDailyManuscriptPage(page, request);
        List<MiniReadingDailyManuscriptView> records = result.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        List<String> codeList = records.stream().map(MiniReadingDailyManuscriptView::getManuscriptCode).collect(Collectors.toList());
        List<ReadingLastReadingUserView> list = readingMapper.getLastReadingUser(codeList);
        Map<String, List<String>> map = list.stream().collect(Collectors.groupingBy(ReadingLastReadingUserView::getManuscriptCode, Collectors.mapping(ReadingLastReadingUserView::getName, Collectors.toList())));
        records.forEach(view -> view.setLastReadingUser(map.getOrDefault(view.getManuscriptCode(), Collections.emptyList())));
        return records;
    }

    /**
     * 自动创建每日一读稿件
     * 如果当天没有每日一读，则查询上周相同星期几的稿件模板进行复制
     * 该方法会插入新数据，不会更新或删除现有数据
     *
     * @return 是否创建成功
     */
    @Transactional
    public Boolean autoCreateDailyManuscript() {
        LocalDate today = LocalDate.now();

        // 检查当天是否已有每日一读记录
        LambdaQueryWrapper<ReadingDaily> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ReadingDaily::getDayDate, today);
        queryWrapper.eq(ReadingDaily::getDeleted, 0);
        Long count = readingDailyMapper.selectCount(queryWrapper);

        if (count > 0) {
            log.info("当天已存在每日一读记录，跳过创建");
            return Boolean.FALSE;
        }

        // 获取当天是星期几（1-7，周一到周日）
        int dayOfWeek = today.getDayOfWeek().getValue();
        // 计算上周相同星期几的日期
        LocalDate lastWeekSameDay = today.minusWeeks(1);
        log.info("今天是星期{}，查询上周{}的稿件", dayOfWeek, lastWeekSameDay);

        // 查询上周相同星期几的每日一读记录
        LambdaQueryWrapper<ReadingDaily> templateQuery = new LambdaQueryWrapper<>();
        templateQuery.eq(ReadingDaily::getDayDate, lastWeekSameDay);
        templateQuery.eq(ReadingDaily::getDeleted, 0);
        ReadingDaily templateDaily = readingDailyMapper.selectOne(templateQuery);

        if (templateDaily == null) {
            log.warn("未找到上周{}({})的每日一读记录", dayOfWeek, lastWeekSameDay);
            return Boolean.FALSE;
        }

        // 检查上周该日期是否有稿件，按排序字段升序查询
        LambdaQueryWrapper<ReadingDailyManuscript> manuscriptQuery = new LambdaQueryWrapper<>();
        manuscriptQuery.eq(ReadingDailyManuscript::getDailyCode, templateDaily.getCode());
        manuscriptQuery.eq(ReadingDailyManuscript::getDeleted, 0);
        manuscriptQuery.orderByAsc(ReadingDailyManuscript::getSort);
        List<ReadingDailyManuscript> templateManuscripts = readingDailyManuscriptMapper.selectList(manuscriptQuery);

        if (CollectionUtils.isEmpty(templateManuscripts)) {
            log.warn("上周{}({})没有稿件数据", dayOfWeek, lastWeekSameDay);
            return Boolean.FALSE;
        }

        log.info("找到上周{}({})的模板，共{}条稿件", dayOfWeek, lastWeekSameDay, templateManuscripts.size());

        // 创建当天的每日一读记录
        ReadingDaily newDaily = new ReadingDaily();
        newDaily.setCode(CodeGenerator.READING_DAILY_CODE.getCode());
        newDaily.setDayDate(today);
        newDaily.setStatus(CommonConstant.COMMON_STATUS_ENABLED);
        newDaily.setCreateBy(-1L);
        newDaily.setCreateTime(LocalDateTime.now());
        readingDailyMapper.insert(newDaily);
        log.info("创建每日一读记录成功，code: {}", newDaily.getCode());

        // 复制上周的稿件关联关系
        List<ReadingDailyManuscript> newManuscripts = new ArrayList<>();
        int sort = 1;
        for (ReadingDailyManuscript template : templateManuscripts) {
            ReadingDailyManuscript newManuscript = new ReadingDailyManuscript();
            newManuscript.setDailyCode(newDaily.getCode());
            newManuscript.setManuscriptCode(template.getManuscriptCode());
            newManuscript.setSort(sort++);
            newManuscript.setCreateBy(-1L);
            newManuscript.setCreateTime(LocalDateTime.now());
            newManuscripts.add(newManuscript);
        }
        readingDailyManuscriptMapper.insertBatch(newManuscripts);
        log.info("复制稿件关联关系成功，共{}条", newManuscripts.size());

        return Boolean.TRUE;
    }
}
