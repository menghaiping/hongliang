package com.yoao.plugin.hl.service.onlineStudy;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.boot.utils.ListUtil;
import com.yoao.plugin.hl.constant.CategoryConstant;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.onlineStudy.*;
import com.yoao.plugin.hl.entity.lecturer.LecturerDO;
import com.yoao.plugin.hl.entity.onlineStudy.*;
import com.yoao.plugin.hl.mapper.lecturer.LecturerMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.*;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.category.GetCategoryProductByCategoryResp;
import com.yoao.plugin.hl.vo.onlineStudy.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 线上课程
 * </p>
 *
 * @author xl
 * @since 2020-09-11
 */

@Slf4j
@Service
public class OnlineStudyServiceImpl {
    @Autowired
    private OnlineStudyMapper onlineStudyMapper;
    @Autowired
    @Lazy
    private OnlineStudyVideoServiceImpl onlineStudyVideoService;
    @Autowired
    @Lazy
    private OnlineStudyColumnServiceImpl onlineStudyColumnService;
    @Autowired
    @Lazy
    private OnlineStudyArticleServiceImpl onlineStudyArticleService;
    @Autowired
    @Lazy
    private OnlineStudyMaterialServiceImpl onlineStudyMaterialService;
    @Autowired
    private LecturerMapper lecturerMapper;

    @Autowired(required = false)
    private OnlineStudyColumnDtlMapper onlineStudyColumnDtlMapper;
    @Autowired
    private CustomerOnlineStudyLearnMapper customerOnlineStudyLearnMapper;

    @Autowired
    private OnlineStudyVideoMapper onlineStudyVideoMapper;

    @Autowired
    private OnlineStudyColumnMapper onlineStudyColumnMapper;
    @Autowired
    private SystemCacheService systemCacheService;
    @Autowired
    private CustomerOnlineStudyMapper customerOnlineStudyMapper;
    @Autowired
    private OnlineStudyOperatingRecordMapper operatingRecordMapper;
    final long MAX_SIZE = 1024 * 1024 * 1024; // 1GB
    private static final long EXPORT_MAX_SIZE = 10000L; // 导出最大条数
    private static final String YY_MM_DD_CN = "yy年MM月dd日";
    private static final String LOCAL_START_TIME = "startTime";
    private static final String LOCAL_END_TIME = "endTime";

    /**
     * 查询线上课程列表
     *
     * @return
     */
    public IPage<GetOnlineStudyOnlinePageView> getOnlineStudyPage(GetOnlineStudyPageReq req) {
        //时间戳转换
        req.setMinGmtCreate(DateUtil.timestampToLocalDateTime(req.getMinGmtCreateLong()));
        req.setMaxGmtCreate(DateUtil.timestampToLocalDateTime(req.getMaxGmtCreateLong()));
        req.setMinGmtModified(DateUtil.timestampToLocalDateTime(req.getMinGmtModifiedLong()));
        req.setMaxGmtModified(DateUtil.timestampToLocalDateTime(req.getMaxGmtModifiedLong()));

        Page<GetOnlineStudyOnlinePageView> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();
        if (StringUtils.isNotBlank(req.getCode())) {
            List<String> onlineStudyCodes = ListUtil.convertToList(req.getCode());
            params.put("onlineStudyCodes", onlineStudyCodes);
        }
        Page<GetOnlineStudyOnlinePageView> onlineStudyPage = onlineStudyMapper.getOnlineStudyPage(page, params);
        if (CollectionUtils.isEmpty(onlineStudyPage.getRecords())) {
            return new Page<>();
        }
        //组装对应信息
        onlineStudyPage.getRecords().forEach(t -> {
            t.setCategoryName(systemCacheService.getDictNameByCode(t.getCategoryCode()));
        });
        return onlineStudyPage;
    }

    /**
     * 导出线上课程列表：与 getOnlineStudyPage 使用同一套筛选条件，不分页（最多 EXPORT_MAX_SIZE 条）
     *
     * @param req 与列表页相同的查询条件
     * @return 导出行数据
     */
    public List<ExportOnlineStudyResp> exportOnlineStudy(GetOnlineStudyPageReq req) {
        req.setPageNum(1L);
        req.setPageSize(EXPORT_MAX_SIZE);
        List<GetOnlineStudyOnlinePageView> records = this.getOnlineStudyPage(req).getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return records.stream().map(item -> {
            ExportOnlineStudyResp resp = new ExportOnlineStudyResp();
            resp.setCode(item.getCode());
            resp.setTitle(item.getTitle());
            resp.setCategoryName(item.getCategoryName());
            resp.setLecturerName(item.getLecturerName());
            resp.setUnitPrice(this.formatUnitPrice(item.getUnitPrice()));
            resp.setStudyTypeName(systemCacheService.getDictNameByCode(item.getStudyType()));
            resp.setSubNum(item.getSubNum());
            resp.setStatusName(systemCacheService.getDictNameByCode(item.getStatus()));
            resp.setCreateTime(Objects.isNull(item.getCreateTime()) ? "" : item.getCreateTime().format(formatter));
            resp.setUpdateTime(Objects.isNull(item.getUpdateTime()) ? "" : item.getUpdateTime().format(formatter));
            resp.setIsPrepositionName(CommonConstant.YES.equals(item.getIsPreposition()) ? "是" : "否");
            return resp;
        }).collect(Collectors.toList());
    }

    /**
     * 价格由分转元，去掉无意义的小数尾零
     */
    private String formatUnitPrice(Integer unitPrice) {
        if (Objects.isNull(unitPrice)) {
            return "";
        }
        return new BigDecimal(unitPrice).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
    }


    /**
     * 查询线上课程详情 - 基本信息
     *
     * @param code
     * @return
     */
    public GetOnlineStudyDetailView getOnlineStudyById(String code) {
        //查询基本信息
        OnlineStudyEntity byId = onlineStudyMapper.selectByCode(code);

        if (byId == null) {
            throw new BizException("[{0}]，该项数据不存在，请刷新后重试", "code:" + code);
        }

        GetOnlineStudyDetailView resp = CopierCopyUtils.convertTo(byId, GetOnlineStudyDetailView.class);


        //所属类别名称
        if (StringUtils.isNotBlank(byId.getCategoryCode())) {
            resp.setCategoryName(systemCacheService.getDictNameByCode(byId.getCategoryCode()));

        }

        //查询主图
        resp.setMainPicFilePath(onlineStudyMaterialService.getStudyMainPic(resp.getCode()));

        //讲师名称
        if (StringUtils.isNotBlank(resp.getLecturerCode())) {
            LecturerDO lecturer = lecturerMapper.getByCode(resp.getLecturerCode());
            if (lecturer != null) {
                resp.setLecturerName(lecturer.getName());
            }
        }

        //图文详情拼接
        if (CommonConstant.DICT_ONLINE_STUDY_TYPE_ARTICLE.equals(byId.getStudyType())) {
            OnlineStudyArticleEntity article = onlineStudyArticleService.getOnlineStudyDetails(resp.getCode());
            StringBuilder details = new StringBuilder();
            if (Objects.nonNull(article)) {
                if (StringUtils.isNotBlank(article.getFreeContent())) {
                    details.append(article.getFreeContent());
                }
                if (StringUtils.isNotBlank(article.getPaidContent())) {
                    details.append(article.getPaidContent());
                }
                resp.setShowAuthType(article.getShowAuthType());
                resp.setShowAuthTypeName(systemCacheService.getDictNameByCode(article.getShowAuthType()));
            }
            resp.setStudyDetails(details.toString());
        }
        if (CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO.equals(byId.getStudyType())) {
            OnlineStudyVideoEntity video = onlineStudyVideoMapper.lambdaQuery().select(OnlineStudyVideoEntity::getMediaType)
                    .eq(OnlineStudyVideoEntity::getOnlineStudyCode, byId.getCode()).one();
            if (Objects.nonNull(video)) {
                resp.setMediaType(video.getMediaType());
            }
        }


        return resp;
    }


    /**
     * 获取线上课程-课程资源
     *
     * @param req
     * @return
     */
    public GetOnlineStudyResourcesDetailView getOnlineStudyResources(GetOnlineStudyResourcesDetailReq req) {
        GetOnlineStudyResourcesDetailView resp = new GetOnlineStudyResourcesDetailView();
        resp.setOnlineStudyMaterials(onlineStudyMaterialService.getOnlineStudyMaterials(req.getCode()));

        if (CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO.equals(req.getStudyType())) {
            OnlineStudyVideoEntity video = onlineStudyVideoService.getOnlineStudyVideo(req.getCode());
            if (video != null) {
                GetOnlineStudyVideoView getOnlineStudyVideoView = CopierCopyUtils.convertTo(video, GetOnlineStudyVideoView.class);
                if (StringUtils.isNotBlank(getOnlineStudyVideoView.getMediaResourceType()) && CommonConstant.DICT_RESOURCE_STORE_TYPE_LINK
                        .equals(getOnlineStudyVideoView.getMediaResourceType())) {
                    getOnlineStudyVideoView.setPositiveMedia(getOnlineStudyVideoView.getPositiveMedia());
                }
                resp.setOnlineStudyVideo(getOnlineStudyVideoView);
            }
        }
        return resp;
    }

    /**
     * 查询线上课程选择列表
     *
     * @param req
     * @return
     */
    public IPage<GetOnlineStudySelectView> getStudyOnlineSelectPage(GetOnlineStudySelectReq req) {
        IPage<GetOnlineStudySelectView> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();
        IPage<GetOnlineStudySelectView> onlineStudySelectPage = onlineStudyMapper.getOnlineStudySelectPage(page, params);
        if (CollectionUtils.isNotEmpty(onlineStudySelectPage.getRecords())) {
            onlineStudySelectPage.getRecords().forEach(t -> {
                t.setStatusName(systemCacheService.getDictNameByCode(t.getStatus()));
                t.setStudyTypeName(systemCacheService.getDictNameByCode(t.getStudyType()));
            });
        }
        return onlineStudySelectPage;
    }

    /**
     * 记录存储在 PostgreSQL 的 t_online_study_operating_record，按线上课程编码过滤，按操作时间倒序。
     */
    public IPage<GetOnlineStudyOperatingRecordView> onlineStudyOperatingRecord(OnlineStudyOperatingRecordReq req) {
        if (StringUtils.isBlank(req.getOnlineStudyCode())) {
            return new Page<>();
        }
        Page<OnlineStudyOperatingRecordEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        LambdaQueryWrapper<OnlineStudyOperatingRecordEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(OnlineStudyOperatingRecordEntity::getOnlineStudyCode, req.getOnlineStudyCode());
        qw.orderByDesc(OnlineStudyOperatingRecordEntity::getCreateTime);
        operatingRecordMapper.selectPage(page, qw);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return new Page<>();
        }
        List<Long> operators = page.getRecords().stream().map(OnlineStudyOperatingRecordEntity::getOperator).toList();
        List<SysUserInfoView> sysUserList = operatingRecordMapper.selectUsernameAndCodeById(operators);
        Map<Long, SysUserInfoView> userMap = sysUserList.stream()
                .collect(Collectors.toMap(SysUserInfoView::getUserId, u -> u, (a, b) -> a));
        List<GetOnlineStudyOperatingRecordView> records = page.getRecords().stream().map(e -> {
            GetOnlineStudyOperatingRecordView view = new GetOnlineStudyOperatingRecordView();
            view.setId(e.getId());
            view.setGmtCreate(e.getCreateTime());
            view.setOperatingContent(e.getOperatingContent());
            view.setOperatingFrontStatus(e.getOperatingFrontStatus());
            view.setOperatingFrontStatusName(systemCacheService.getDictNameByCode(e.getOperatingFrontStatus()));
            view.setOperatingLaterStatus(e.getOperatingLaterStatus());
            view.setOperatingLaterStatusName(systemCacheService.getDictNameByCode(e.getOperatingLaterStatus()));
            //操作人展示为 姓名(编码)：批量查 sys_user 后按 id 匹配
            String operatorName = null;
            String operatorCode = null;
            SysUserInfoView sysUser = userMap.get(e.getOperator());
            if (Objects.nonNull(sysUser)) {
                operatorName = sysUser.getUsername();
                operatorCode = sysUser.getCode();
            }
            if (StringUtils.isBlank(operatorCode)) {
                operatorCode = String.valueOf(e.getOperator());
            }
            view.setOperator(StringUtils.isNotBlank(operatorName)
                    ? operatorName + "(" + operatorCode + ")" : operatorCode);
            return view;
        }).collect(Collectors.toList());

        IPage<GetOnlineStudyOperatingRecordView> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        return result;
    }

    /**
     * 获取线上课程学习数据计数图表数据（兼容 zhenghe-bmp 的 getOnlineStudyChar）。
     * 严格对齐原实现逻辑：取专栏子课编码 -> 按音视频类型/未删除/近6个月过滤学习记录
     * -> 按 MySQL %Y-%U(周)/%Y-%m(月) 分桶计数 -> 计算每周/每月起止与 xaxisName -> 按 monthOrWeek 排序。
     * 数据源由 MongoDB t_statistics_online_study_pv_log 改为 PostgreSQL t_customer_online_study_learn。
     *
     * @param req code=专栏编码；type=1按周、2按月
     * @return 计数图表数据
     */
    public List<GetOnlineStudyCharResp> getOnlineStudyChar(GetOnlineStudyCharReq req) {
        // 1. 取专栏下所有子课编码
        List<String> onlineStudyCodes = onlineStudyColumnDtlMapper.lambdaQuery()
                .eq(OnlineStudyColumnDtlEntity::getParentStudyCode, req.getCode())
                .list().stream().map(OnlineStudyColumnDtlEntity::getOnlineStudyCode).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(onlineStudyCodes)) {
            return Collections.emptyList();
        }
        // 2. 过滤条件：音视频单课(productType=VIDEO)、未删除(isDelete=0)、子课编码命中、近6个月
        LocalDateTime nowTime = LocalDateTime.now();
        LocalDateTime beforeNowTime = nowTime.minusMonths(GlobalConstant.Number.SIX_LONG);
        List<CustomerOnlineStudyLearnEntity> learnList = customerOnlineStudyLearnMapper.lambdaQuery()
                .eq(CustomerOnlineStudyLearnEntity::getOnlineStudyType, CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO)
                .eq(CustomerOnlineStudyLearnEntity::getDeleted, GlobalConstant.Number.ZERO_INT)
                .in(CustomerOnlineStudyLearnEntity::getOnlineStudyCode, onlineStudyCodes)
                .ge(CustomerOnlineStudyLearnEntity::getCreateTime, beforeNowTime)
                .le(CustomerOnlineStudyLearnEntity::getCreateTime, nowTime)
                .list();
        if (CollectionUtils.isEmpty(learnList)) {
            return Collections.emptyList();
        }
        // 3. 按 date 分桶汇总查看次数
        Map<String, Long> countMap = new LinkedHashMap<>();
        for (CustomerOnlineStudyLearnEntity learn : learnList) {
            String date = mysqlDateBucket(learn.getCreateTime(), GlobalConstant.Number.ONE_INT == req.getType());
            long checkNum = null == learn.getCheckNum() ? 0L : learn.getCheckNum().longValue();
            countMap.merge(date, checkNum, Long::sum);
        }
        // 4. 组装返回（对应源 peek 内 start/end 计算与排序）
        List<GetOnlineStudyCharResp> mappedResults = new ArrayList<>();
        for (Map.Entry<String, Long> entry : countMap.entrySet()) {
            GetOnlineStudyCharResp item = new GetOnlineStudyCharResp();
            item.setDate(entry.getKey());
            item.setValue(entry.getValue());
            String[] dateStr = entry.getKey().split(GlobalConstant.Symbol.SHORT_LINE);
            String year = dateStr[0];
            String monthOrWeek = dateStr[1];
            String startTime;
            String endTime;
            if (GlobalConstant.Number.ONE_INT == req.getType()) {
                Map<String, String> weekRangeMap = getWeekRangeMap(Integer.parseInt(year), Integer.parseInt(monthOrWeek) + 1);
                startTime = weekRangeMap.get(LOCAL_START_TIME);
                endTime = weekRangeMap.get(LOCAL_END_TIME);
            } else {
                LocalDateTime startDateTime = LocalDateTime.of(Integer.parseInt(year), Integer.parseInt(monthOrWeek), 1, 0, 0, 0);
                startTime = localDateToString(startDateTime, YY_MM_DD_CN);
                LocalDateTime nextMonthStartDateTime = LocalDateTime.of(Integer.parseInt(year), Integer.parseInt(monthOrWeek) + 1, 1, 0, 0, 0);
                LocalDateTime endDateTime = nextMonthStartDateTime.minusDays(1);
                endTime = localDateToString(endDateTime, YY_MM_DD_CN);
            }
            item.setYear(year);
            item.setMonthOrWeek(monthOrWeek);
            item.setStartTime(startTime);
            item.setEndTime(endTime);
            item.setXaxisName(startTime.concat(GlobalConstant.Symbol.SHORT_LINE).concat(endTime));
            mappedResults.add(item);
        }
        mappedResults.sort(Comparator.comparing(GetOnlineStudyCharResp::getMonthOrWeek));
        return mappedResults;
    }

    /**
     * 复刻源 Mongo DateToString 的 %Y-%U(周)/%Y-%m(月) 分桶，返回 "年-周(0基)" 或 "年-月(2位)" 字符串。
     */
    private static String mysqlDateBucket(LocalDateTime t, boolean weekly) {
        if (weekly) {
            int sundayIndex = (t.getDayOfWeek().getValue() + 6) % 7; // 周日=0
            int week = (t.getDayOfYear() - 1 + sundayIndex) / 7;     // MySQL %U：周日为一周起点，0基
            return String.format("%d-%02d", t.getYear(), week);
        }
        return String.format("%d-%02d", t.getYear(), t.getMonthValue());
    }

    /**
     * 复刻源 DateUtil.getWeekRangeMap：以周一为起点、最小4天，取某年某周(1基)的周一~周日范围。
     */
    private static Map<String, String> getWeekRangeMap(int year, int week) {
        Map<String, String> dateMap = new HashMap<>(8);
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.setMinimalDaysInFirstWeek(4);
        int weekYear = calendar.get(Calendar.YEAR);
        calendar.setWeekDate(weekYear, week, Calendar.MONDAY);
        Date time = calendar.getTime();
        String startTime = new SimpleDateFormat(YY_MM_DD_CN).format(time);
        dateMap.put(LOCAL_START_TIME, startTime);
        calendar.setWeekDate(weekYear, week, Calendar.SUNDAY);
        time = calendar.getTime();
        String endTime = new SimpleDateFormat(YY_MM_DD_CN).format(time);
        dateMap.put(LOCAL_END_TIME, endTime);
        return dateMap;
    }

    /**
     * 复刻源 DateUtil.localDateToString。
     */
    private static String localDateToString(LocalDateTime localDateTime, String pattern) {
        if (null == localDateTime || null == pattern) {
            return null;
        }
        return DateTimeFormatter.ofPattern(pattern).format(localDateTime);
    }

    /**
     * 写入线上课程操作记录（兼容 zhenghe-bmp 的 operatingRecord）。
     *
     * @param operatingContent 操作内容，如 新建/编辑/上架/下架
     * @param frontStatus      操作前状态字典值
     * @param laterStatus      操作后状态字典值
     * @param onlineStudyCode  线上课程编码
     * @param userId           操作人id
     */
    public void saveOperatingRecord(String operatingContent, String frontStatus,
                                     String laterStatus, String onlineStudyCode, Long userId) {
        if (StringUtils.isBlank(onlineStudyCode)) {
            return;
        }
        OnlineStudyOperatingRecordEntity entity = new OnlineStudyOperatingRecordEntity();
        entity.setOnlineStudyCode(onlineStudyCode);
        entity.setOperatingContent(operatingContent);
        entity.setOperator(userId);
        entity.setOperatingFrontStatus(frontStatus);
        entity.setOperatingLaterStatus(laterStatus);
        entity.setCreateBy(userId);
        entity.setCreateTime(LocalDateTime.now());
        operatingRecordMapper.insert(entity);
    }

    /**
     * 批量删除线上课程
     *
     * @param req
     * @return {@link boolean}
     * @author xl
     * @date 2020/12/3 11:49
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteStudyOnlineBatch(CodeListRequest req) {
        if (CollectionUtils.isEmpty(req.getCodes())) {
            throw new BizException(" 批量选择的数据，一条都不存在！");
        }
        /*Boolean existOrder = studyOrderService.existOnlineStudyOrder(req);
        if (existOrder) {
            throw new BusinessException("课程已存在订单无法删除，只能做下架处理！");
        }*/
        List<OnlineStudyEntity> studyList = onlineStudyMapper.lambdaQuery()
                .select(OnlineStudyEntity::getCode, OnlineStudyEntity::getStudyType, OnlineStudyEntity::getId)
                .ne(OnlineStudyEntity::getStatus, CommonConstant.DICT_COURSE_STATUS_ON_SHELF)
                .in(OnlineStudyEntity::getCode, req.getCodes())
                .list();
        if (CollectionUtils.isEmpty(studyList)) {
            throw new BizException(" 批量选择的数据，一条都不存在！");
        }

        studyList.forEach(
                item ->
                        this.deleteStudyOnline(item.getId(), item.getCode(), item.getStudyType(), req.getUserId())
        );
        /*if (CollectionUtils.isNotEmpty(req.getCodes())) {
            //同步类目信息
            categoryDisplayService.setUpSynchronization(
                    new SetUpSynchronizationReq(req.getUserId(), req.getCodeList())
            );
        }*/

        return true;

    }

    /**
     * 删除线上课程
     *
     * @param id
     * @param onlineStudyCode
     * @param studyType
     * @param userId
     * @return
     */

    private boolean deleteStudyOnline(Long id, String onlineStudyCode, String studyType, Long userId) {
        this.delCommonPart(onlineStudyCode, userId);

        //判断线上课程类型 删除对应表数据
        if (CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO.equals(studyType)) {
            //删除课程资源
            onlineStudyVideoService.delStudyVideo(onlineStudyCode, userId);
        } else if (CommonConstant.DICT_ONLINE_STUDY_TYPE_ARTICLE.equals(studyType)) {
            //删除图文表
            onlineStudyArticleService.delStudyArticle(onlineStudyCode, userId);
        } else if (CommonConstant.DICT_ONLINE_STUDY_TYPE_COLUMN.equals(studyType)) {
            //删除专栏表
            onlineStudyColumnService.delStudyColumn(onlineStudyCode, userId);
            //删除专栏关联课程
            onlineStudyColumnService.delOnlineStudyColumnDtl(onlineStudyCode, userId);
        } else {
            log.error("未知的线上课程类型。onlineStudyType:{}", studyType);
            throw new BizException("未知的字典类型");
        }
        return onlineStudyMapper.removeBatchById(Collections.singletonList(id), userId) > 0;
    }

    /**
     * 批量修改线上课程上下架状态
     *
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStudyOnlineStatusList(UpdateOnlineStudyStatusListReq req, String jobNumber) {
        List<OnlineStudyEntity> collect = req.getUpdateStatusList().stream()
                .map(item -> {
                    OnlineStudyEntity study = onlineStudyMapper.selectById(item.getId());
                    if (Objects.nonNull(study)) {
                        String oldStatus = study.getStatus();

                        study.setStatus(item.getStatus());
                        study.setUpdateBy(req.getUserId());
                        if (item.getStatus().equals(CommonConstant.DICT_COURSE_STATUS_ON_SHELF)) {
                            study.setOnlineTime(LocalDateTime.now());
                            study.setFirstOnlineTime(study.getFirstOnlineTime() == null ? LocalDateTime.now() : study.getFirstOnlineTime());
                        }
                        onlineStudyMapper.updateById(study);
                        // 写入操作记录（上架/下架）
                        this.saveOperatingRecord(systemCacheService.getDictNameByCode(item.getStatus()),
                                oldStatus, item.getStatus(), study.getCode(), req.getUserId());
                    }
                    return study;
                }).filter(t -> !Objects.isNull(t)).collect(Collectors.toList());
        return Boolean.TRUE;
    }


    /**
     * 保存课程共有部分
     *
     * @param onlineStudyCode
     * @param userId
     */
    public void saveCommonPart(String onlineStudyCode, Integer unitPrice, AddOnlineStudyCommonPartReq req, Long userId, String oldCategoryCode) {
        //保存课程图片
        onlineStudyMaterialService.saveOnlineStudyMaterials(onlineStudyCode, req.getOnlineStudyMaterials(), userId);

        /*if (StringUtils.isNotBlank(req.getCategoryCode())) {
            //同步类目信息
            List<String> categoryCodes = new ArrayList<>();
            categoryCodes.add(req.getCategoryCode());
            if (oldCategoryCode != null) {
                categoryCodes.add(oldCategoryCode);
            }
            categoryDisplayService.setUpSynchronization(
                    new SetUpSynchronizationReq(categoryCodes, userId)
            );
        }*/
    }

    /**
     * 删除课程共有部分
     *
     * @param onlineStudyCode
     * @param userId
     */
    public void delCommonPart(String onlineStudyCode, Long userId) {
        //删除课程图片
        this.onlineStudyMaterialService.delStudyMaterial(onlineStudyCode, userId);

    }


    /**
     * 提取公共方法
     * 保存上架时间   线上课程code  课程类型
     *
     * @param autoOnlineTimeLong
     * @param study
     * @param userId
     * @param studyType
     */
    public void saveOnlineStudy(Long autoOnlineTimeLong, OnlineStudyEntity study, Long userId, String studyType, List<AddOnlineStudyMaterialReq> onlineStudyMaterials) {
        //只有专栏会判断微信道具id
        if (Objects.nonNull(study.getUnitPrice()) && study.getUnitPrice() > 0 && StringUtils.isBlank(study.getProductId()) && CommonConstant.DICT_ONLINE_STUDY_TYPE_COLUMN.equals(studyType)) {
            throw new BizException("单价大于0时，微信道具id不能为空");
        }
        study.setAutoOnlineTime(DateUtil.timestampToLocalDateTime(autoOnlineTimeLong));
        if (CommonConstant.DICT_ONLINE_STUDY_TYPE_ARTICLE.equals(studyType)) {
            study.setCode(CodeGenerator.STUDY_ONLINE_DO_CODE.getShortCode() + "TW");
        } else if (CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO.equals(studyType)) {
            study.setCode(CodeGenerator.STUDY_ONLINE_DO_CODE.getShortCode() + "DK");
        } else if (CommonConstant.DICT_ONLINE_STUDY_TYPE_COLUMN.equals(studyType)) {
            study.setCode(CodeGenerator.STUDY_ONLINE_DO_CODE.getShortCode() + "ZL");
        }
        study.setCreateBy(userId);
        study.setStudyType(studyType);

        if (CommonConstant.DICT_COURSE_STATUS_ON_SHELF.equals(study.getStatus())) {
            study.setOnlineTime(LocalDateTime.now());
            study.setFirstOnlineTime(LocalDateTime.now());
        }

        //保存课程主图
        study.setImgMain(this.saveMainPicPath(onlineStudyMaterials));
        onlineStudyMapper.insert(study);
        // 写入操作记录（新建）
        this.saveOperatingRecord("新建", null, study.getStatus(), study.getCode(), userId);
    }

    public String saveMainPicPath(List<AddOnlineStudyMaterialReq> onlineStudyMaterials) {
        List<AddOnlineStudyMaterialReq> mainImg = onlineStudyMaterials.stream().filter(filer ->
                CommonConstant.COURSE_MATERIAL_PICTURE_TYPE_MASTER.equals(filer.getMaterialBizType())).collect(Collectors.toList());
        if (!org.springframework.util.CollectionUtils.isEmpty(mainImg)) {
            return mainImg.get(0).getFilePath();
        }
        return "";
    }

    /**
     * 提取公共方法
     * 获取线上课程详情
     *
     * @param
     * @return
     */
    public GetOnlineStudyDetailForEditView getOnlineStudyDetail(String code) {
        OnlineStudyEntity onlineStudyEntity = onlineStudyMapper.selectByCode(code);
        GetOnlineStudyDetailForEditView resp = CopierCopyUtils.convertTo(onlineStudyEntity, GetOnlineStudyDetailForEditView.class);
        //课程图片
        resp.setOnlineStudyMaterials(CopierCopyUtils.convertTo(onlineStudyMaterialService.getOnlineStudyMaterials(resp.getCode()), GetOnlineStudyMaterialView.class));
        if (StringUtils.isNotBlank(resp.getLecturerCode())) {
            LecturerDO lecturer = lecturerMapper.getByCode(resp.getLecturerCode());
            if (lecturer != null) {
                resp.setLecturerName(lecturer.getName());
                resp.setLecturerCode(lecturer.getCode());
            }
        }
        return resp;
    }


    /**
     * 获得线上课程订单产品信息-多个
     *
     * @param req
     * @return {@link GetOrderProductView}
     * @author xl
     * @date 2020/12/8 14:49
     */
    public GetOrderProductView getStudyOrderProducts(GetOrderProductReq req) {
        Map<String, Integer> codesMap = req.getProductCodes().stream()
                .collect(Collectors.toMap(GetOrderProductDetailReq::getProductCode, GetOrderProductDetailReq::getBuyNum));
        List<String> codes = new ArrayList<>(codesMap.keySet());
        List<GetStudyOrderProductDetailView> studyList = onlineStudyMapper.getOrderProductDetailList(codes);
        if (studyList.size() != codes.size()) {
            List<String> studyCodes = studyList.stream()
                    .map(GetStudyOrderProductDetailView::getProductCode)
                    .toList();
            throw new BizException("[{0}]，该项数据不存在，请刷新后重试", "code:" + codes
                    .stream().
                    filter(item -> !studyCodes.contains(item)));
        }
        GetOrderProductView product = new GetOrderProductView();
        List<GetOrderProductDetailView> productDetails = studyList.stream()
                .map(item -> {
                            GetOrderProductDetailView resp = CopierCopyUtils.convertTo(item, GetOrderProductDetailView.class);
                            resp.setBuyNum(codesMap.get(item.getProductCode()));
                            resp.setProductType(req.getProductType());
                            resp.setBuyPrice(resp.getUnitPrice());
                            resp.setProductId(resp.getProductId());
                            return resp;
                        }
                ).collect(Collectors.toList());
        product.setProductDetails(productDetails);
        return product;
    }


    /**
     * 线上课程定时-上架
     *
     * @param userId
     * @return {@link Integer}
     * @author xl
     * @date 2020/12/25 10:06
     */
    @Transactional(rollbackFor = Exception.class)
    public Integer jobOnlineStudyOnline(Long userId) {
        LocalDateTime currentDate = LocalDateTime.now();
        LambdaQueryWrapper<OnlineStudyEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper
                .select(OnlineStudyEntity::getId, OnlineStudyEntity::getFirstOnlineTime)
                .eq(OnlineStudyEntity::getOnlineSetType, CommonConstant.DICT_ONLINE_SET_TYPE_SETTING_SCHEDULED)
                .eq(OnlineStudyEntity::getStatus, CommonConstant.DICT_COURSE_STATUS_DRAFT)
                .lt(OnlineStudyEntity::getAutoOnlineTime, currentDate);
        List<OnlineStudyEntity> studyList = onlineStudyMapper.selectList(lambdaQueryWrapper);

        if (CollectionUtils.isEmpty(studyList)) {
            return 0;
        }

        int count = 0;
        for (OnlineStudyEntity studyDO : studyList) {
            boolean result = onlineStudyMapper.lambdaUpdate()
                    .set(OnlineStudyEntity::getStatus, CommonConstant.DICT_COURSE_STATUS_ON_SHELF)
                    .set(OnlineStudyEntity::getUpdateTime, LocalDateTime.now())
                    .set(OnlineStudyEntity::getOnlineTime, currentDate)
                    .set(OnlineStudyEntity::getOnlineTime, studyDO.getFirstOnlineTime() == null ? currentDate : studyDO.getFirstOnlineTime())
                    .set(OnlineStudyEntity::getUpdateBy, userId)
                    .eq(OnlineStudyEntity::getId, studyDO.getId())
                    .update();
            if (result) {
                // 写入操作记录（定时上架）
                this.saveOperatingRecord("上架",
                        CommonConstant.DICT_COURSE_STATUS_DRAFT, CommonConstant.DICT_COURSE_STATUS_ON_SHELF,
                        studyDO.getCode(), userId);
                ++count;
            }
        }
        return count;
    }


    public List<GetOnlineStudyCategoryAssociationPageDTO> getCategoryAssociationCourseList(List<String> list) {
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        List<GetOnlineStudyCategoryAssociationPageDTO> resp = onlineStudyMapper.getCategoryAssociationCourseList(list);
        resp.forEach(item -> {
            item.setTypeName(systemCacheService.getDictNameByCode(item.getType()));
            item.setStatusName(systemCacheService.getDictNameByCode(item.getStatus()));
            item.setImage(item.getImage());
        });
        return resp;
    }

    public List<GetCategoryProductByCategoryResp> getCategoryProductByCategory(List<String> list) {
        List<OnlineStudyEntity> onlineStudyDOList = onlineStudyMapper.lambdaQuery()
                .select(
                        OnlineStudyEntity::getCode,
                        OnlineStudyEntity::getCategoryCode
                )
                .in(OnlineStudyEntity::getCategoryCode, list)
                .list();
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(onlineStudyDOList)) {
            return Collections.emptyList();
        }
        return onlineStudyDOList.stream()
                .map(e -> {
                    GetCategoryProductByCategoryResp resp = new GetCategoryProductByCategoryResp();
                    resp.setCode(e.getCode());
                    resp.setCategoryCode(e.getCategoryCode());
                    resp.setSortNo(0);
                    resp.setType(CategoryConstant.CATEGORY_TYPE_ONLINE_COURSES);
                    return resp;
                })
                .collect(Collectors.toList());
    }


    public List<GetOnlineStudyEquityFeignResp> getCustomerOnlineStudyEquityResp(GetOnlineStudyEquityReq req) {
        //查询客户所有线上课程的权益（仅激活中的权益视为生效，已取消/过期等不参与权限判定）
        List<CustomerOnlineStudyEntity> customerEquity = customerOnlineStudyMapper.lambdaQuery().
                eq(CustomerOnlineStudyEntity::getEquityCustomerCode, req.getEquityCustomerCode()).
                eq(CustomerOnlineStudyEntity::getStatus, CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_ACTIVATED).list();

        Map<String, CustomerOnlineStudyEntity> customerMap = Collections.emptyMap();
        List<String> customerEquityOnlineStudyCodeList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(customerEquity)) {
            customerMap = customerEquity.stream().collect(Collectors.toMap(CustomerOnlineStudyEntity::getOnlineStudyCode, v -> v, (k1, k2) -> k1));
            customerEquityOnlineStudyCodeList =
                    customerEquity.stream().filter(item -> CommonConstant.NO.equals(item.getIsEquityExpire())
                                    || DateUtil.isWithinPeriod(LocalDateTime.now(), item.getEquityStartDate(), item.getEquityEndDate()))
                            .map(CustomerOnlineStudyEntity::getOnlineStudyCode).collect(Collectors.toList());
        }
        //查询线上课程权益所需线上课程详情
        List<GetOnlineStudyCustomerResp> onlineStudyDetails = this.getCustomerOnlineStudyDetail(req.getOnlineStudyCodes());

        //线上课程信息
        Map<String, GetOnlineStudyCustomerResp> onlineStudyDetailMap = onlineStudyDetails
                .stream()
                .collect(Collectors.toMap(GetOnlineStudyCustomerResp::getOnlineStudyCode, v -> v, (k1, k2) -> k1));


        return this.getCustomerOnlineStudyEquity(req, customerMap,
                onlineStudyDetailMap, customerEquityOnlineStudyCodeList);
    }


    private List<GetOnlineStudyEquityFeignResp> getCustomerOnlineStudyEquity(GetOnlineStudyEquityReq req,
                                                                             Map<String, CustomerOnlineStudyEntity> finalCustomerMap,

                                                                             Map<String, GetOnlineStudyCustomerResp> onlineStudyDetailMap,

                                                                             List<String> customerEquityOnlineStudyCodeList
    ) {
        return req.getOnlineStudyCodes().stream().map(
                studyCode -> {
                    GetOnlineStudyEquityFeignResp resp = new GetOnlineStudyEquityFeignResp();
                    resp.setOnlineStudyCode(studyCode);
                    boolean isAuthority = Boolean.FALSE;
                    if (MapUtils.isNotEmpty(finalCustomerMap) && Objects.nonNull(finalCustomerMap.get(studyCode))) {
                        CustomerOnlineStudyEntity study = finalCustomerMap.get(studyCode);
                        if (CommonConstant.NO.equals(study.getIsEquityExpire())) {
                            isAuthority = Boolean.TRUE;
                        } else {
                            isAuthority = DateUtil.isWithinPeriod(LocalDateTime.now(), study.getEquityStartDate(), study.getEquityEndDate());
                        }
                    }
                    if (isAuthority) {
                        resp.setIsAuthority(CommonConstant.YES);
                    } else {
                        //权益表没有权益数据则去判断身份信息
                        GetOnlineStudyCustomerResp studyDetail = onlineStudyDetailMap.get(studyCode);
                        if (ObjectUtils.isEmpty(studyDetail)) {
                            resp.setIsAuthority(CommonConstant.NO);
                            return resp;
                        }
                        //1.0元定价(图文不需要判断0元定价)
                        if (!CommonConstant.DICT_ONLINE_STUDY_TYPE_ARTICLE.equals(studyDetail.getStudyType())
                                && GlobalConstant.Number.ZERO_INT == studyDetail.getUnitPrice()) {
                            resp.setIsAuthority(CommonConstant.YES);
                            return resp;
                        }


                        //不是专栏判断该所属专栏是否有权限
                        if (!CommonConstant.DICT_ONLINE_STUDY_TYPE_COLUMN.equals(studyDetail.getStudyType())) {
                            if (!org.springframework.util.CollectionUtils.isEmpty(studyDetail.getColumnDtls())) {
                                this.getColumnDtlAuthority(studyDetail.getColumnDtls(), req.getEquityCustomerCode(), resp, req.getColumnCode());
                            }
                            //专栏要判断该专栏所属线下课程有没有权限
                        }

                        if (StringUtils.isBlank(resp.getIsAuthority())) {
                            resp.setIsAuthority(CommonConstant.NO);
                        }
                    }
                    return resp;
                }).collect(Collectors.toList());
    }

    private void getColumnDtlAuthority(List<OnlineStudyColumnCustomerDtlResp> columnDtls,
                                       String customerCode, GetOnlineStudyEquityFeignResp resp,
                                       String columnCode) {
        if (org.springframework.util.CollectionUtils.isEmpty(columnDtls)) {
            return;
        }
        //音视频所属说由专栏
        List<String> columnCodes = columnDtls.stream().map(OnlineStudyColumnCustomerDtlResp::getColumnCode).collect(Collectors.toList());
        //如果特定专栏，则只判断该专栏是否有权限
        if (!StringUtils.isEmpty(columnCode)) {
            columnCodes = columnCodes.stream().filter(filter -> filter.equals(columnCode)).collect(Collectors.toList());
        }
        if (org.springframework.util.CollectionUtils.isEmpty(columnCodes)) {
            return;
        }
        //看专栏是否有权限
        List<GetOnlineStudyEquityFeignResp> studyEquityList = this.getCustomerOnlineStudyEquityResp(new GetOnlineStudyEquityReq(customerCode, columnCodes));
        List<GetOnlineStudyEquityFeignResp> hasAuthorityList = studyEquityList
                .stream().filter(filter -> CommonConstant.YES.equals(filter.getIsAuthority())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(hasAuthorityList)) {
            resp.setIsAuthority(CommonConstant.YES);
        }
    }


    public List<GetOnlineStudyCustomerResp> getCustomerOnlineStudyDetail(List<String> codes) {
        if (CollectionUtils.isEmpty(codes)) {
            return Collections.emptyList();
        }
        List<OnlineStudyEntity> studyList = onlineStudyMapper
                .lambdaQuery()
                .select(OnlineStudyEntity::getCode, OnlineStudyEntity::getUnitPrice, OnlineStudyEntity::getStudyType)
                .in(OnlineStudyEntity::getCode, codes)
                .list();
        if (CollectionUtils.isEmpty(studyList)) {
            return Collections.emptyList();
        }
        List<String> videoCodes = studyList.stream().filter(t -> t.getStudyType().equals(CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO))
                .map(OnlineStudyEntity::getCode).collect(Collectors.toList());
        Map<String, List<OnlineStudyColumnCustomerDtlResp>> videoMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(videoCodes)) {
            videoMap = this.getOnlineStudyColumnDtls(videoCodes);
        }
        Map<String, List<OnlineStudyColumnCustomerDtlResp>> finalVideoMap = videoMap;
        return studyList
                .stream()
                .map(study -> {
                    GetOnlineStudyCustomerResp resp = new GetOnlineStudyCustomerResp();
                    resp.setOnlineStudyCode(study.getCode());
                    resp.setUnitPrice(study.getUnitPrice());
                    resp.setStudyType(study.getStudyType());
                    //1.如果0元定价则直接返回
                    if (GlobalConstant.Number.ZERO_INT == resp.getUnitPrice()) {
                        return resp;
                    }
                    //查询线上学习所属专栏信息
                    if (MapUtils.isNotEmpty(finalVideoMap)) {
                        resp.setColumnDtls(finalVideoMap.get(resp.getOnlineStudyCode()));
                    }
                    return resp;
                }).collect(Collectors.toList());
    }

    public Map<String, List<OnlineStudyColumnCustomerDtlResp>> getOnlineStudyColumnDtls(List<String> onlineStudyCode) {
        Map<String, List<OnlineStudyColumnCustomerDtlResp>> columnMap = new HashMap<>();
        if (CollectionUtils.isEmpty(onlineStudyCode)) {
            return columnMap;
        }
        List<OnlineStudyColumnEntity> onlineStudyColumns = onlineStudyColumnMapper.getOnlineStudyColumnDtls(onlineStudyCode);
        if (org.springframework.util.CollectionUtils.isEmpty(onlineStudyColumns)) {
            return columnMap;
        }
        onlineStudyColumns.forEach(column -> {
            OnlineStudyColumnCustomerDtlResp resp = new OnlineStudyColumnCustomerDtlResp();
            resp.setColumnCode(column.getCode());
            resp.setPublishChapterNum(column.getPublishChapterNum());
            if (CollectionUtils.isNotEmpty(columnMap.get(column.getOnlineStudyCode()))) {
                columnMap.get(column.getOnlineStudyCode()).add(resp);
            } else {
                List<OnlineStudyColumnCustomerDtlResp> columnList = new ArrayList<>();
                columnList.add(resp);
                columnMap.put(column.getOnlineStudyCode(), columnList);
            }
        });
        return columnMap;
    }
}




