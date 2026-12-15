package com.yoao.plugin.hl.service.onlineStudy;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.onlineStudy.*;
import com.yoao.plugin.hl.mapper.title.PaperCustomerMapper;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyColumnTabDTO;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyColumnDtlEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyColumnEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyCollectEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyVideoEntity;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyColumnDtlMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyCollectMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyColumnMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMaterialMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyVideoMapper;
import com.yoao.plugin.hl.mapper.order.OrderMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.util.AesUtil;
import com.yoao.plugin.hl.vo.onlineStudy.*;
import com.yoao.plugin.hl.vo.order.GetMyOrderPageDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.yoao.boot.common.CopierCopyUtils.convertTo;


/**
 * 功能描述
 *
 * @author xl
 * @date 2020/9/15 16:32
 */
@Slf4j
@Service
public class OnlineStudyColumnServiceImpl {
    @Autowired
    private OnlineStudyColumnMapper onlineStudyColumnMapper;
    @Autowired
    @Lazy
    private OnlineStudyServiceImpl onlineStudyService;
    @Autowired
    private OnlineStudyMapper onlineStudyMapper;
    @Autowired
    private OnlineStudyColumnDtlMapper onlineStudyColumnDtlMapper;
    @Autowired
    private OnlineStudyVideoMapper onlineStudyVideoMapper;
    @Autowired
    private OnlineStudyCollectMapper onlineStudyCollectMapper;
    @Autowired
    @Lazy
    private OnlineStudyArticleServiceImpl onlineStudyArticleService;
    @Autowired
    @Lazy
    private OnlineStudyVideoServiceImpl onlineStudyVideoService;
    @Autowired
    private OnlineStudyMaterialMapper onlineStudyMaterialMapper;
    @Autowired
    private SystemCacheService systemCacheService;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private PaperCustomerMapper paperCustomerMapper;
    // 播放地址加密秘钥
    private static final String PASSWORD = "UDX3MOH8DNGILU9X49N0DXGGG38I9Y70";

    /**
     * 新增线上课程--专栏
     *
     * @param req
     * @param userId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public OnlineStudyEntity addStudyOnlineColumn(AddOnlineStudyColumnReq req, Long userId, String jobNumber) {
        OnlineStudyEntity onlineStudyEntity = convertTo(req, OnlineStudyEntity.class);

        onlineStudyService.saveOnlineStudy(req.getAutoOnlineTimeLong(), onlineStudyEntity, userId, CommonConstant.DICT_ONLINE_STUDY_TYPE_COLUMN,
                req.getOnlineStudyMaterials());


        OnlineStudyColumnEntity onlineStudyColumnEntity = new OnlineStudyColumnEntity();
        onlineStudyColumnEntity.setCode(CodeGenerator.ONLINE_STUDY_COLUMN_DO_CODE.getCode());
        onlineStudyColumnEntity.setOnlineStudyCode(onlineStudyEntity.getCode());
        onlineStudyColumnEntity.setCreateBy(userId);
        if (req.getOnlineStudyColumnDtls() != null) {
            onlineStudyColumnEntity.setPublishChapterNum(req.getOnlineStudyColumnDtls().size());
        } else {
            onlineStudyColumnEntity.setPublishChapterNum(GlobalConstant.Number.ZERO_INT);
        }
        onlineStudyColumnMapper.insert(onlineStudyColumnEntity);

        AddOnlineStudyCommonPartReq commonPartReq = convertTo(req, AddOnlineStudyCommonPartReq.class);
        if (commonPartReq != null) {
            onlineStudyService.saveCommonPart(onlineStudyEntity.getCode(), onlineStudyEntity.getUnitPrice(), commonPartReq, userId, null);
        }

        //保存专栏关联的线上课程
        this.saveOnlineStudyColumnDtl(onlineStudyEntity.getCode(), req.getOnlineStudyColumnDtls(), userId);
        return onlineStudyEntity;
    }


    /**
     * 获取专栏修改页
     *
     * @param code
     * @return
     */
    public GetOnlineStudyColumnForEditView getOnlineStudyColumnForEdit(String code) {
        GetOnlineStudyDetailForEditView resp = onlineStudyService.getOnlineStudyDetail(code);

        GetOnlineStudyColumnForEditView columnEditResp = GetOnlineStudyColumnForEditView.builder()
                .onlineStudyResp(resp)
                .build();

        OnlineStudyColumnEntity ColumnEntity = getStudyColumn(resp.getCode());
        if (ColumnEntity != null) {
            /*.setFreeType(ColumnEntity.getFreeType())
                    .setFreeValue(ColumnEntity.getFreeValue())
                    .setIsSingleBuy(ColumnEntity.getIsSingleBuy())*/
            columnEditResp.setOnlineStudyColumnDtls(convertTo(onlineStudyColumnMapper.getOnlineStudyColumnSelect(resp.getCode()), GetOnlineStudySelectView.class));
        }
        return columnEditResp;
    }

    /**
     * 修改专栏
     *
     * @param req
     * @param userId
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStudyOnlineColumn(UpdateOnlineStudyColumnReq req, Long userId, String jobNumber) {
        OnlineStudyEntity onlineStudyEntity = convertTo(req, OnlineStudyEntity.class);
        OnlineStudyEntity item = onlineStudyMapper.selectByCode(req.getCode());
        if (null == item) {
            throw new BizException("[{0}]，该项数据不存在，请刷新后重试", "code:" + req.getCode());
        }

        onlineStudyEntity.setAutoOnlineTime(DateUtil.timestampToLocalDateTime(req.getAutoOnlineTimeLong()));
        onlineStudyEntity.setUpdateBy(userId);
        //修改课程主图
        onlineStudyEntity.setImgMain(onlineStudyService.saveMainPicPath(req.getOnlineStudyMaterials()));
        if (req.getOnlineSetType().equals(CommonConstant.DICT_ONLINE_SET_TYPE_SETTING_NOW)) {
            onlineStudyEntity.setOnlineTime(LocalDateTime.now());
            onlineStudyEntity.setFirstOnlineTime(item.getFirstOnlineTime() == null ? LocalDateTime.now() : item.getFirstOnlineTime());
        }
        if (onlineStudyEntity.getUnitPrice() > 0 && StringUtils.isBlank(onlineStudyEntity.getProductId())) {
            throw new BizException("单价大于0时，微信道具id不能为空");
        }
        onlineStudyMapper.updateByCode(onlineStudyEntity, req.getCode());
        // 写入操作记录（编辑）
        onlineStudyService.saveOperatingRecord("编辑", item.getStatus(), item.getStatus(), item.getCode(), userId);
        delStudyColumn(item.getCode(), userId);
        OnlineStudyColumnEntity onlineStudyColumnEntity = new OnlineStudyColumnEntity();
        onlineStudyColumnEntity.setCode(CodeGenerator.ONLINE_STUDY_COLUMN_DO_CODE.getCode());
        onlineStudyColumnEntity.setOnlineStudyCode(item.getCode());
        /*onlineStudyColumnEntity.setIsSingleBuy(req.getIsSingleBuy());
        onlineStudyColumnEntity.setFreeType(req.getFreeType());
        onlineStudyColumnEntity.setFreeValue(req.getFreeValue());*/
        onlineStudyColumnEntity.setCreateBy(userId);
        if (req.getOnlineStudyColumnDtls() != null) {
            onlineStudyColumnEntity.setPublishChapterNum(req.getOnlineStudyColumnDtls().size());
        } else {
            onlineStudyColumnEntity.setPublishChapterNum(GlobalConstant.Number.ZERO_INT);
        }
        onlineStudyColumnMapper.insert(onlineStudyColumnEntity);

        onlineStudyService.delCommonPart(item.getCode(), userId);

        AddOnlineStudyCommonPartReq commonPartReq = convertTo(req, AddOnlineStudyCommonPartReq.class);
        if (commonPartReq != null) {
            onlineStudyService.saveCommonPart(item.getCode(), item.getUnitPrice(), commonPartReq, userId, item.getCategoryCode());
        }

        //重新保存专栏关联的线上课程
        this.delOnlineStudyColumnDtl(item.getCode(), userId);
        this.saveOnlineStudyColumnDtl(item.getCode(), req.getOnlineStudyColumnDtls(), userId);

    }

    /**
     * 保存专栏关联的线上课程
     *
     * @param onlineStudyCode
     * @param onlineStudyColumnDtlReqs
     * @param userId
     */
    public void saveOnlineStudyColumnDtl(String onlineStudyCode, List<AddOnlineStudyColumnDtlReq> onlineStudyColumnDtlReqs, Long userId) {
        if (onlineStudyColumnDtlReqs == null || onlineStudyColumnDtlReqs.size() <= 0) {
            return;
        }
        List<OnlineStudyColumnDtlEntity> onlineStudyColumnDtl = onlineStudyColumnDtlReqs.stream()
                .map(item -> {
                    OnlineStudyColumnDtlEntity onlineStudyColumnDtlEntity = new OnlineStudyColumnDtlEntity();
                    onlineStudyColumnDtlEntity.setOnlineStudyCode(item.getOnlineStudyCode());
                    onlineStudyColumnDtlEntity.setParentStudyCode(onlineStudyCode);
                    onlineStudyColumnDtlEntity.setSortNo(item.getSortNo());
                    onlineStudyColumnDtlEntity.setCreateBy(userId);
                    return onlineStudyColumnDtlEntity;
                }).collect(Collectors.toList());
        onlineStudyColumnDtlMapper.insertBatch(onlineStudyColumnDtl);
    }


    /**
     * 获取专栏-组合配置详情
     *
     * @param onlineStudyCode
     * @return
     */
    public GetOnlineStudyCombDetailView getOnlineStudyCombDetail(String onlineStudyCode) {
        GetOnlineStudyCombDetailView resp = new GetOnlineStudyCombDetailView();
        // OnlineStudyColumnEntity onlineStudyColumnComdetail = onlineStudyColumnMapper.getOnlineStudyColumnComdetail(onlineStudyCode);
       /* if (Objects.nonNull(onlineStudyColumnComdetail) && Objects.nonNull(onlineStudyColumnComdetail.getIsSingleBuy())) {
            resp.setIsSingleBuy(onlineStudyColumnComdetail.getIsSingleBuy());
        } else {*/
        resp.setIsSingleBuy(CommonConstant.YES);
        /*}*/
        //查询关联课程
        List<GetOnlineStudyCombArticleDetailView> videos = onlineStudyColumnMapper.getOnlineStudyColumnComStudyList(onlineStudyCode, CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO);
        resp.setCombVideoList(videos);

        List<GetOnlineStudyCombArticleDetailView> articles =
                onlineStudyColumnMapper.getOnlineStudyColumnComStudyList(onlineStudyCode, CommonConstant.DICT_ONLINE_STUDY_TYPE_ARTICLE);

        //转换字典

        resp.setIsSingleBuyName(systemCacheService.getDictNameByCode(resp.getIsSingleBuy()));

        resp.setCombArticleList(articles);
        return resp;
    }

    /**
     * 删除专栏关联的线上课程
     *
     * @param onlineStudyCode
     * @param userId
     */
    public void delOnlineStudyColumnDtl(String onlineStudyCode, Long userId) {
        LambdaUpdateWrapper<OnlineStudyColumnDtlEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OnlineStudyColumnDtlEntity::getParentStudyCode, onlineStudyCode);
        onlineStudyColumnDtlMapper.delete(updateWrapper);
    }

    /**
     * 删除专栏表
     *
     * @param onlineStudyCode
     * @param userId
     */
    public void delStudyColumn(String onlineStudyCode, Long userId) {
        LambdaQueryWrapper<OnlineStudyColumnEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(OnlineStudyColumnEntity::getOnlineStudyCode, onlineStudyCode);
        onlineStudyColumnMapper.delete(lambdaQueryWrapper);
    }

    /**
     * 获取专栏表
     *
     * @param onlineStudyCode
     * @return
     */
    public OnlineStudyColumnEntity getStudyColumn(String onlineStudyCode) {
        LambdaQueryWrapper<OnlineStudyColumnEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OnlineStudyColumnEntity::getOnlineStudyCode, onlineStudyCode);
        return onlineStudyColumnMapper.selectOne(queryWrapper);
    }
    public Boolean setIsPreposition(SetIsPrepositionReq req) {
        LambdaUpdateWrapper<OnlineStudyColumnEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(OnlineStudyColumnEntity::getUpdateBy, req.getUserId());
        updateWrapper.set(OnlineStudyColumnEntity::getIsPreposition, req.getIsPreposition());
        if (CommonConstant.YES.equals(req.getIsPreposition())) {
            //校验排序是否合规
            OnlineStudyColumnEntity columnDO = onlineStudyColumnMapper.lambdaQuery()
                    .eq(OnlineStudyColumnEntity::getIsPreposition, CommonConstant.YES)
                    .eq(OnlineStudyColumnEntity::getPrepositionSort, req.getPrepositionSort())
                    .ne(OnlineStudyColumnEntity::getOnlineStudyCode, req.getColumnCode())//排除自己原有的
                    .one();
            if (!ObjectUtils.isEmpty(columnDO)) {
                throw new BizException("置顶顺序已存在，请更改顺序");
            }
            updateWrapper.set(OnlineStudyColumnEntity::getPrepositionSort, req.getPrepositionSort());
        } else {
            updateWrapper.set(OnlineStudyColumnEntity::getPrepositionSort, null);
        }
        updateWrapper.eq(OnlineStudyColumnEntity::getOnlineStudyCode, req.getColumnCode());
        updateWrapper.set(OnlineStudyColumnEntity::getUpdateTime, LocalDateTime.now());
        return onlineStudyColumnMapper.update(updateWrapper)>0;
    }

    public Integer prepositionMaxSort() {
        //取置顶最大排序+1
        OnlineStudyColumnEntity onlineStudyColumnDO = onlineStudyColumnMapper.lambdaQuery()
                .select(OnlineStudyColumnEntity::getPrepositionSort)
                .eq(OnlineStudyColumnEntity::getIsPreposition, CommonConstant.YES)
                .orderByDesc(OnlineStudyColumnEntity::getPrepositionSort)
                .last("limit 1")
                .one();
        return !ObjectUtils.isEmpty(onlineStudyColumnDO) && !ObjectUtils.isEmpty(onlineStudyColumnDO.getPrepositionSort()) ? onlineStudyColumnDO.getPrepositionSort() + 1 : 1;
    }

    /**
     * 移动端-专栏列表-学科页签：有上架专栏的学科（学科下无内容不返回）
     *
     * @return 页签列表
     */
    public List<GetCustomerOnlineStudyColumnTabResp> getCustomerOnlineStudyColumnTabs() {
        List<GetCustomerOnlineStudyColumnTabDTO> list = onlineStudyColumnMapper.getCustomerOnlineStudyColumnTabs(CommonConstant.DICT_COURSE_STATUS_ON_SHELF);
        return convertTo(list, GetCustomerOnlineStudyColumnTabResp.class);
    }

    /**
     * 移动端-专栏列表：置顶（is_preposition=yes_no_yes）的按 preposition_sort 正序排在最前；
     * 其余按 sortBy 排序（heat-热度（默认）/price-价格/time-上线时间），升降序由 PageRequest.sort 控制（true=升序，默认降序）
     *
     * @param req 学科、课程名称、排序方式、分页参数
     * @return 分页结果
     */
    public IPage<GetCustomerOnlineStudyColumnPageResp> getCustomerOnlineStudyColumnPage(GetCustomerOnlineStudyColumnPageReq req) {
        IPage<GetCustomerOnlineStudyColumnPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();

        page = onlineStudyColumnMapper.getCustomerOnlineStudyColumnPage(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        List<String> columnCodes = page.getRecords().stream().map(GetCustomerOnlineStudyColumnPageDTO::getColumnCode).filter(StringUtils::isNotBlank).distinct()
                .collect(Collectors.toList());
        //批量查询当前客户对专栏的权限
        Map<String, String> authorityMap = this.getColumnAuthorityMap(req.getCustomerCode(), columnCodes);
        return page.convert(item -> {
            GetCustomerOnlineStudyColumnPageResp resp = convertTo(item, GetCustomerOnlineStudyColumnPageResp.class);
            //学科名称
            resp.setCategoryName(systemCacheService.getDictNameByCode(item.getCategoryCode()));
            //已学百分比（音视频类型，单位：秒）
            resp.setLearnedPercent(this.calcLearnedPercent(item.getSubNum(), item.getLearnedNum()));
            //是否有权限
            resp.setIsAuthority(authorityMap.getOrDefault(item.getColumnCode(), CommonConstant.NO));
            return resp;
        });
    }

    /**
     * 批量获取客户对专栏的权限（是否有权益）
     *
     * @param customerCode 客户编号
     * @param columnCodes 专栏编号列表
     * @return 专栏编号 -> 是否有权限
     */
    private Map<String, String> getColumnAuthorityMap(String customerCode, List<String> columnCodes) {
        if (CollectionUtils.isEmpty(columnCodes)) {
            return Collections.emptyMap();
        }
        return onlineStudyService.getCustomerOnlineStudyEquityResp(new GetOnlineStudyEquityReq(customerCode, columnCodes))
                .stream()
                .filter(item -> StringUtils.isNotBlank(item.getOnlineStudyCode()))
                .collect(Collectors.toMap(GetOnlineStudyEquityFeignResp::getOnlineStudyCode,
                        item -> StringUtils.defaultIfBlank(item.getIsAuthority(), CommonConstant.NO), (k1, k2) -> k1));
    }

    /**
     * 移动端-我的课程（仅专栏）：客户已开通且有效的专栏权益，按开通权益时间倒序
     *
     * @param req 学科、课程名称、分页参数
     * @return 分页结果
     */
    public List<GetMyOnlineStudyColumnPageResp> getMyOnlineStudyColumnPage(GetMyOnlineStudyColumnPageReq req) {
        IPage<GetMyOnlineStudyColumnPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();

        page = onlineStudyColumnMapper.getMyOnlineStudyColumnPage(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new ArrayList<>();
        }
        return page.convert(item -> {
            GetMyOnlineStudyColumnPageResp resp = convertTo(item, GetMyOnlineStudyColumnPageResp.class);
            //学科名称
            resp.setCategoryName(systemCacheService.getDictNameByCode(item.getCategoryCode()));
            //已学百分比（已学集数 / 子集数）
            resp.setLearnedPercent(this.calcLearnedPercent(item.getSubNum(), item.getLearnedNum()));
            return resp;
        }).getRecords();
    }

    /**
     * 移动端-我的收藏（仅专栏）：客户收藏的专栏，按收藏时间倒序
     *
     * @param req 课程名称、分页参数
     * @return 分页结果
     */
    public List<GetMyCollectOnlineStudyColumnPageResp> getMyCollectOnlineStudyColumnPage(GetMyCollectOnlineStudyColumnPageReq req) {
        IPage<GetMyCollectOnlineStudyColumnPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();

        page = onlineStudyColumnMapper.getMyCollectOnlineStudyColumnPage(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new ArrayList<>();
        }
        return page.convert(item -> {
            GetMyCollectOnlineStudyColumnPageResp resp = convertTo(item, GetMyCollectOnlineStudyColumnPageResp.class);
            //学科名称
            resp.setCategoryName(systemCacheService.getDictNameByCode(item.getCategoryCode()));
            return resp;
        }).getRecords();
    }

    /**
     * 移动端-学习总时长：客户所有单课（音视频单课）的时长总和
     * = 学习完成次数 × 视频时长 + 当前学习时长，不看单课是否上下架
     *
     * @param req 客户编码（token 注入）
     * @return 学习总时长（秒 + 文案，如 201时5分）
     */
    public GetMyOnlineStudyTotalDurationResp getMyOnlineStudyTotalDuration(GetMyOnlineStudyTotalDurationReq req) {
        Long totalSeconds = onlineStudyColumnMapper.getCustomerOnlineStudyTotalDuration(req.toBeanMap());
        if (totalSeconds == null) {
            totalSeconds = 0L;
        }
        GetMyOnlineStudyTotalDurationResp resp = new GetMyOnlineStudyTotalDurationResp();
        resp.setTotalDurationTime(totalSeconds);
        //文案：X时Y分
        resp.setTotalDurationText(totalSeconds / 3600 + "时" + totalSeconds % 3600 / 60 + "分");

        Integer count = paperCustomerMapper.countSubmittedTestByCustomer(req.getCustomerCode());
        count = count == null ? 0 : count;
        resp.setAnswerCount(Long.valueOf(count));
        return resp;
    }

    /**
     * 移动端-我的订单列表：客户购买的线上课程订单，一行一个订单明细，按下单时间倒序
     *
     * @param req 产品名称、分页参数
     * @return 分页结果
     */
    public List<GetMyOrderPageResp> getMyOrderPage(GetMyOrderPageReq req) {
        IPage<GetMyOrderPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());

        page = orderMapper.getMyOnlineStudyOrderPage(page, req.toBeanMap());
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return Collections.emptyList();
        }
        return page.convert(item -> {
            GetMyOrderPageResp resp = convertTo(item, GetMyOrderPageResp.class);
            //订单状态名称
            resp.setOrderStatusName(systemCacheService.getDictNameByCode(item.getOrderStatus()));
            return resp;
        }).getRecords();
    }

    /**
     * 移动端-我的订单详情：按订单编码查询当前客户的线上课程订单及其商品明细
     *
     * @param req 订单编码（客户编码由 token 注入）
     * @return 订单详情
     */
    public GetMyOrderDetailResp getMyOrderDetail(GetMyOrderDetailReq req) {
        GetMyOrderPageDTO dto = orderMapper.getMyOrderDetail(req.getOrderCode(), req.getCustomerCode());
        if (dto == null) {
            return new GetMyOrderDetailResp();
        }
        GetMyOrderDetailResp resp = convertTo(dto, GetMyOrderDetailResp.class);
        //订单状态名称
        resp.setOrderStatusName(systemCacheService.getDictNameByCode(dto.getOrderStatus()));
        return resp;
    }

    /**
     * 移动端-正在学习（仅专栏）：客户学习过的专栏，按最近学习时间倒序（分页）
     *
     * @param req 客户编码（token 注入）、分页参数
     * @return 正在学习的专栏分页结果
     */
    public List<GetLearningOnlineStudyColumnResp> getLearningOnlineStudyColumnList(GetLearningOnlineStudyColumnReq req) {
        IPage<GetLearningOnlineStudyColumnDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();
        page = onlineStudyColumnMapper.getLearningOnlineStudyColumnList(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return Collections.emptyList();
        }
        return page.convert(item -> {
            GetLearningOnlineStudyColumnResp resp = convertTo(item, GetLearningOnlineStudyColumnResp.class);
            //学科名称
            resp.setCategoryName(systemCacheService.getDictNameByCode(item.getCategoryCode()));
            //已学百分比（已学集数 / 子集数）
            resp.setLearnedPercent(this.calcLearnedPercent(item.getSubNum(), item.getLearnedNum()));
            return resp;
        }).getRecords();
    }

    /**
     * 移动端-专栏详情
     *
     * @param req 专栏编码 + 客户编码（token 注入）
     * @return 专栏详情，专栏不存在或已下架时抛业务异常
     */
    public GetCustomerOnlineStudyColumnDetailResp getCustomerOnlineStudyColumnDetail(GetCustomerOnlineStudyColumnDetailReq req) {
        //查专栏
        GetCustomerOnlineStudyColumnInfoDTO column = onlineStudyColumnMapper.getCustomerOnlineStudyColumnDetail(req.toBeanMap());
        if (column == null) {
            throw new BizException("专栏不存在或已下架");
        }
        GetCustomerOnlineStudyColumnDetailResp resp = CopierCopyUtils.convertTo(column, GetCustomerOnlineStudyColumnDetailResp.class);
        //学科名称
        resp.setCategoryName(systemCacheService.getDictNameByCode(column.getCategoryCode()));
        //是否有权益：专栏价格为 0（免费专栏）直接视为有权益，否则查权益
        if (column.getUnitPrice() != null && column.getUnitPrice() == 0) {
            resp.setHasEquity(Boolean.TRUE);
        } else {
            resp.setHasEquity(this.hasColumnEquity(req.getCustomerCode(), req.getColumnCode()));
        }

        //查子集（目录）
        List<GetCustomerOnlineStudyColumnDetailDTO> list = onlineStudyColumnMapper.getCustomerOnlineStudyColumnChapterList(req.toBeanMap());
        if (CollectionUtils.isEmpty(list)) {
            return resp;
        }
        //目录 + 每集已学百分比
        AtomicInteger seq = new AtomicInteger(1);
        List<GetCustomerOnlineStudyColumnChapterResp> chapterList = list.stream().map(item -> {
            GetCustomerOnlineStudyColumnChapterResp chapter = convertTo(item, GetCustomerOnlineStudyColumnChapterResp.class);
            chapter.setSeq(seq.getAndIncrement());
            chapter.setIsCurrent(CommonConstant.NO);
            chapter.setLearnedPercent(this.calcChapterLearnedPercent(item.getLearnDurationTime(), item.getMediaTime(), item.getLearnCompleteCnt()));
            return chapter;
        }).collect(Collectors.toList());
        //已学集数：已学百分比 100 的集数
        int learnedNum = (int) chapterList.stream()
                .filter(chapter -> Integer.valueOf(100).equals(chapter.getLearnedPercent()))
                .count();
        //最近播放的子集：取最近有学习记录的那一集；都没有学习记录时取第一集（已上架子集中排序最小的一集）
        int latestIndex = IntStream.range(0, list.size())
                .filter(index -> list.get(index).getLastLearnTime() != null)
                .boxed()
                .max(Comparator.comparing(index -> list.get(index).getLastLearnTime()))
                .orElse(0);
        chapterList.get(latestIndex).setIsCurrent(CommonConstant.YES);
        //学习到哪个单课：没有学习进度记录时，兜底返回最近播放的子集（没有记录即第一集）
        if (StringUtils.isBlank(resp.getOnlineStudySeq())) {
            resp.setOnlineStudySeq(chapterList.get(latestIndex).getChapterCode());
        }

        //总集数：根据已上架的子集数量算
        resp.setTotalChapterNum(chapterList.size());
        resp.setLearnedNum(learnedNum);
        resp.setLearnedPercent(this.calcLearnedPercent(chapterList.size(), learnedNum));
        resp.setChapterList(chapterList);
        return resp;
    }

    /**
     * 移动端-单课播放信息：返回播放地址
     *
     * @return 播放信息，单课不存在时权益为 false、播放地址为空
     */
    public GetOnlineStudyPlayInfoResp getOnlineStudyPlayInfo(GetOnlineStudyPlayInfoReq req) {
        GetOnlineStudyPlayInfoDTO playInfo = onlineStudyColumnMapper.getOnlineStudyPlayInfo(req.toBeanMap());
        GetOnlineStudyPlayInfoResp resp = ObjectUtils.isEmpty(playInfo)
                ? new GetOnlineStudyPlayInfoResp()
                : CopierCopyUtils.convertTo(playInfo, GetOnlineStudyPlayInfoResp.class);
        resp.setOnlineStudyCode(req.getOnlineStudyCode());
        //是否有权益：已购专栏不限上下架；免费（价格0）专栏必须上架；未购且已下架视为不存在
        boolean hasEquity = false;
        if (playInfo != null && StringUtils.isNotBlank(playInfo.getColumnCode())) {
            boolean onShelf = CommonConstant.DICT_COURSE_STATUS_ON_SHELF.equals(playInfo.getColumnStatus());
            boolean freeColumn = playInfo.getColumnUnitPrice() != null && playInfo.getColumnUnitPrice() == 0;
            if (freeColumn) {
                //免费专栏没有购买动作，下架后不可播放
                if (!onShelf) {
                    throw new BizException("专栏不存在或已下架");
                }
                hasEquity = true;
            } else {
                //付费专栏：已购不受上下架限制；未购必须上架，下架视为不存在
                hasEquity = this.hasColumnEquity(req.getCustomerCode(), playInfo.getColumnCode());
                if (!hasEquity && !onShelf) {
                    throw new BizException("专栏不存在或已下架");
                }
            }
        }
        resp.setHasEquity(hasEquity);
        resp.setPositiveMedia(encryptAES(resp.getPositiveMedia()));
        return resp;
    }
    @Transactional(rollbackFor = Exception.class)
    public Boolean collectOnlineStudy(CollectOnlineStudyReq req) {
        LocalDateTime now = LocalDateTime.now();
        //已存在记录（收藏过或取消过）则改为已收藏，避免同一客户 + 同一课程重复插数据
        OnlineStudyCollectEntity like = onlineStudyCollectMapper.lambdaQuery()
                .eq(OnlineStudyCollectEntity::getOnlineStudyCode, req.getOnlineStudyCode())
                .eq(OnlineStudyCollectEntity::getCustomerCode, req.getCustomerCode())
                .one();
        if (like != null) {
            return onlineStudyCollectMapper.lambdaUpdate()
                    .eq(OnlineStudyCollectEntity::getId, like.getId())
                    .set(OnlineStudyCollectEntity::getStatus, CommonConstant.YES)
                    .set(OnlineStudyCollectEntity::getUpdateBy, req.getCustomerUserId())
                    .set(OnlineStudyCollectEntity::getUpdateTime, now)
                    .update();
        }
        OnlineStudyCollectEntity entity = CopierCopyUtils.convertTo(req, OnlineStudyCollectEntity.class);
        entity.setCode(CodeGenerator.ONLINE_STUDY_COLLECT_CODE.getCode());
        entity.setStatus(CommonConstant.YES);
        entity.setCreateBy(req.getCustomerUserId());
        entity.setUpdateBy(req.getCustomerUserId());
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        return onlineStudyCollectMapper.insert(entity)>0;
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean cancelCollectOnlineStudy(CollectOnlineStudyReq req) {
        LocalDateTime now = LocalDateTime.now();
        OnlineStudyCollectEntity like = onlineStudyCollectMapper.lambdaQuery()
                .eq(OnlineStudyCollectEntity::getOnlineStudyCode, req.getOnlineStudyCode())
                .eq(OnlineStudyCollectEntity::getCustomerCode, req.getCustomerCode())
                .one();
        //没收藏过直接返回成功
        if (like == null) {
            return Boolean.TRUE;
        }
        return onlineStudyCollectMapper.lambdaUpdate()
                .eq(OnlineStudyCollectEntity::getId, like.getId())
                .set(OnlineStudyCollectEntity::getStatus, CommonConstant.NO)
                .set(OnlineStudyCollectEntity::getUpdateBy, req.getCustomerUserId())
                .set(OnlineStudyCollectEntity::getUpdateTime, now)
                .update();
    }

    /**
     * 判断客户对专栏是否有权益：复用线上学习权益判定（激活中 + 在有效期内，0 元专栏直接有权益）
     *
     * @param customerCode 客户编码
     * @param columnCode   专栏编码
     * @return true-有权益
     */
    private boolean hasColumnEquity(String customerCode, String columnCode) {
        List<GetOnlineStudyEquityFeignResp> equityList = onlineStudyService
                .getCustomerOnlineStudyEquityResp(new GetOnlineStudyEquityReq(customerCode, Collections.singletonList(columnCode)));
        return CollectionUtils.isNotEmpty(equityList) && CommonConstant.YES.equals(equityList.get(0).getIsAuthority());
    }

    /**
     * 计算单集已学百分比：完成过（learn_complete_cnt &gt; 0）记 100，否则按 学习时长 / 音视频时长
     *
     * @param learnDurationTime 该客户在这个子集的学习时长（秒）
     * @param mediaTime         子集音视频时长（秒）
     * @param learnCompleteCnt  该客户在这个子集的学习完成次数
     * @return 百分比（0-100）
     */
    private Integer calcChapterLearnedPercent(Long learnDurationTime, Long mediaTime, Integer learnCompleteCnt) {
        if (!ObjectUtils.isEmpty(learnCompleteCnt) && learnCompleteCnt > 0) {
            return 100;
        }
        long media = ObjectUtils.isEmpty(mediaTime) ? 0L : mediaTime;
        long learned = ObjectUtils.isEmpty(learnDurationTime) ? 0L : learnDurationTime;
        if (media <= 0) {
            return 0;
        }
        return Math.min(100, (int) Math.round(learned * 100.0D / media));
    }

    /**
     * 计算已学百分比：已学集数 / 子集数，最大 100
     *
     * @param subNum     子集数
     * @param learnedNum 已学集数
     * @return 百分比（0-100），子集数为 0 时返回 0
     */
    private Integer calcLearnedPercent(Integer subNum, Integer learnedNum) {
        int sub = ObjectUtils.isEmpty(subNum) ? 0 : subNum;
        int learned = ObjectUtils.isEmpty(learnedNum) ? 0 : learnedNum;
        if (sub <= 0) {
            return 0;
        }
        return Math.min(100, (int) Math.round(learned * 100.0D / sub));
    }
    public IPage<GetNotBindColumnOnlineStudyPageResp> getNotBindColumnOnlineStudyPage(GetNotBindColumnOnlineStudyReq req) {
        IPage<GetNotBindColumnOnlineStudyPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();
        IPage<GetNotBindColumnOnlineStudyPageDTO> notBindColumnOnlineStudyPage = onlineStudyMapper.getNotBindColumnOnlineStudyPage(page, params);
        return notBindColumnOnlineStudyPage.convert(item -> convertTo(item, GetNotBindColumnOnlineStudyPageResp.class));
    }
    /**
     * 播放地址加密：AES/CBC/PKCS5Padding，密文为小写十六进制，移动端按同一密钥解密
     *
     * @param content 明文播放地址
     * @return 密文；入参为空时原样返回
     */
    private static String encryptAES(String content) {
        return AesUtil.encryptHex(content, PASSWORD);
    }
}
