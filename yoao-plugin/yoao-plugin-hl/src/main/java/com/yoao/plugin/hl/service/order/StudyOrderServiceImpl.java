package com.yoao.plugin.hl.service.order;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.pay.entity.OrderTradeDtlEntity;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.onlineStudy.AddBuyerRemarksReq;
import com.yoao.plugin.hl.dto.onlineStudy.DelelteBuyerRemarksReq;
import com.yoao.plugin.hl.dto.onlineStudy.GetOnlineOrderPageReq;
import com.yoao.plugin.hl.dto.onlineStudy.GetOrderProductDetailReq;
import com.yoao.plugin.hl.dto.onlineStudy.GetOrderProductReq;
import com.yoao.plugin.hl.dto.order.*;
import com.yoao.plugin.hl.entity.onlineStudy.CustomerOnlineStudyEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OrderSellerRemarksDO;
import com.yoao.plugin.hl.entity.order.OrderDtlEntity;
import com.yoao.plugin.hl.entity.order.OrderEntity;
import com.yoao.plugin.hl.entity.payment.OrderTradeEntity;
import com.yoao.plugin.hl.mapper.onlineStudy.CustomerOnlineStudyMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OrderSellerRemarksMapper;
import com.yoao.plugin.hl.mapper.order.OrderDtlMapper;
import com.yoao.plugin.hl.mapper.order.OrderMapper;
import com.yoao.plugin.api.system.ApiUserService;
import com.yoao.plugin.api.system.SystemUserDTO;
import com.yoao.plugin.hl.mapper.customer.CustomerExtendMapper;
import com.yoao.plugin.hl.mapper.payment.OrderTradeDtlMapper;
import com.yoao.plugin.hl.vo.customer.CustomerInfoView;
import com.yoao.plugin.hl.mapper.payment.OrderTradeMapper;
import com.yoao.plugin.hl.mapper.payment.PaymentConfigMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.service.onlineStudy.OnlineStudyServiceImpl;
import com.yoao.plugin.hl.vo.onlineStudy.GetOrderProductDetailView;
import com.yoao.plugin.hl.vo.onlineStudy.GetOrderProductView;
import com.yoao.plugin.hl.vo.order.*;
import com.yoao.plugin.hl.vo.payment.GetPaymentModeListResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.yoao.boot.utils.DateUtil.timestampToLocalDateTime;

/**
 * 线上课程订单service
 *
 * @author xl
 * @date 2020/12/1 16:18
 */
@Service
@Slf4j
public class StudyOrderServiceImpl extends AbstractOrderStrategy {
    @Autowired
    private OnlineStudyServiceImpl onlineStudyService;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDtlMapper orderDtlMapper;
    @Autowired
    private OrderTradeMapper orderTradeMapper;
    @Autowired
    private RedisCacheService redisCacheService;
    @Autowired
    private PaymentConfigMapper paymentConfigMapper;
    @Autowired
    private CustomerOnlineStudyMapper customerOnlineStudyMapper;
    @Autowired
    private CustomerExtendMapper customerExtendMapper;
    @Autowired
    private ApiUserService apiUserService;
    @Autowired
    private SystemCacheService systemCacheService;
    @Autowired
    private OrderSellerRemarksMapper orderSellerRemarksMapper;
    /**
     * 自身代理，用于同类内部调用时保证被调用方法的 @Transactional 生效
     */
    @Autowired
    @Lazy
    private StudyOrderServiceImpl self;

    /**
     * 超时未支付自动取消的默认取消原因
     */
    public static final String AUTO_CANCEL_REASON_PAY_TIMEOUT = "超时未支付，系统自动取消";
    @Autowired
    private OrderTradeDtlMapper orderTradeDtlMapper;
    @Autowired
    private OrderStrategyContext orderStrategyContext;


    @Transactional(rollbackFor = Exception.class)
    public AddStudyOrderResp addStudyOrder(AddStudyOrderReq req) {
        AddStudyOrderResp resp = new AddStudyOrderResp();
        BaseOrderDTO baseOrderDTO = this.buildOnlineStudyOrder(req);
        AddOrderReturnDTO dto = this.addOrder(baseOrderDTO);
        resp.setOrderCode(this.getOrderCode(dto.getOrderDetail()));
        resp.setOrderTradeCode(dto.getOrderTradeCode());
        resp.setUnpaidTotalAmount(dto.getUnpaidTotalAmount());
        resp.setOrderDetail(dto.getOrderDetail());
        return resp;
    }

    private String getOrderCode(List<OrderDetailDTO> orderDetail) {
        String obj = null;
        if (!org.springframework.util.CollectionUtils.isEmpty(orderDetail)) {
            obj = orderDetail.get(0).getOrderCode();
        }
        return obj;
    }

    public BaseOrderDTO buildOnlineStudyOrder(AddStudyOrderReq req) {
        GetOrderProductReq studyOrderReq = this.getOrderProductReq(req.getProductDetails(),
                CommonConstant.NO, req.getCustomerCode(), CommonConstant.DICT_BUSINESS_PRODUCT_ONLINE_STUDY, req.getProductType()
        );
        GetOrderProductView studyProduct = onlineStudyService.getStudyOrderProducts(studyOrderReq);
        List<String> offShelfProductCodes = studyProduct.getProductDetails().stream()
                .filter(e -> CommonConstant.DICT_COURSE_STATUS_OFF_SHELF.equals(e.getStatus()))
                .map(GetOrderProductDetailView::getProductCode).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(offShelfProductCodes)) {
            throw new BizException("抱歉，该课程已下架，无法购买");
        }
        // 转增订单只改变状态，不生成权益
        String tradeType = CommonConstant.DICT_TRADE_TYPE_ONLINE_STUDY_BUY;
        BaseOrderDTO baseOrderDTO = this.buildBaseOrderDTO(studyProduct, req, tradeType);
        baseOrderDTO.setOrderDtlDTOList(CopierCopyUtils.convertTo(studyProduct.getProductDetails(), BaseOrderDtlDTO.class));
        //产生一笔不可退的产品购买费用
        baseOrderDTO.setIsOrderDtlPurchaseFeeRefund(false);
        return baseOrderDTO;
    }

    public BaseOrderDTO buildBaseOrderDTO(GetOrderProductView product, AddOrderCurrentReq req, String tradeType) {
        BaseOrderDTO baseOrderDTO = new BaseOrderDTO();
        baseOrderDTO.setTradeType(tradeType);
        baseOrderDTO.setBuyerCustomerUserId(req.getBuyerCustomerUserId());
        baseOrderDTO.setBuyerCustomerCode(req.getCustomerCode());
        baseOrderDTO.setCreateBy(req.getUserId());
        baseOrderDTO.setCreateBy(req.getUserId());
        return baseOrderDTO;
    }

    public GetOrderProductReq getOrderProductReq(List<AddOrderProductDetailReq> productDetails, String isFree,
                                                 String buyerCustomerCode, String productType, String tradeType) {
        return new GetOrderProductReq(tradeType, isFree, buyerCustomerCode, productType
                , CopierCopyUtils.convertTo(productDetails, GetOrderProductDetailReq.class));
    }

    public AddOrderReturnDTO addOrder(BaseOrderDTO orderDTO) {
        //返回这个结果主要是为了兼容原来的订单处理方式
        int unpaidTotalAmount = 0;
        //是否存在同一笔交易单
        boolean hasTradeCode = StringUtils.isNotBlank(orderDTO.getOrderTradeCode());
        String orderTradeCode = !hasTradeCode ? CodeGenerator.ORDER_TRADE_CODE.getCode() : orderDTO.getOrderTradeCode();
        orderDTO.setOrderTradeCode(orderTradeCode);
        //抬头
        OrderEntity orderDO = this.addOrderDO(orderDTO);
        // 明细
        this.addOrderDtl(orderDO, orderDTO);
        // 自动产生交易单，多笔订单一起支付时，公用一个交易单抬头
        if (!hasTradeCode && orderDTO.getIsCreateOrderTradeDO()) {
            unpaidTotalAmount = this.addOrderTrade(Lists.newArrayList(orderDO), orderTradeCode);
            orderDTO.setUnpaidTotalAmount(unpaidTotalAmount);
        }
        //订单保存后处理
        if (orderDTO.getIsAutoDoAfterAddOrderSet()) {
            this.processZeroOrder(orderDTO);
        }
        return this.buildProcessResultDto(orderDTO);
    }

    public Boolean processZeroOrder(BaseOrderDTO baseOrderDTO) {
        boolean isProcessZeroOrder = this.supportProcessZeroOrder(baseOrderDTO);
        // 支付处理0元订单配置 && 支持0元订单成立的条件规则
        if (isProcessZeroOrder) {
            //更新交易单状态为已支付
            orderTradeMapper.lambdaUpdate().eq(OrderTradeEntity::getCode, baseOrderDTO.getOrderTradeCode())
                    .set(OrderTradeEntity::getTradeStatus, CommonConstant.DICT_ORDER_TRADE_STATUS_PAY_FINISH)
                    .set(OrderTradeEntity::getUpdateBy, baseOrderDTO.getCreateBy())
                    .set(OrderTradeEntity::getUpdateTime, LocalDateTime.now())
                    .set(OrderTradeEntity::getLastSuccessTime, LocalDateTime.now())
                    .update();
            //更新订单状态
            orderMapper.lambdaUpdate().eq(OrderEntity::getCode, baseOrderDTO.getCode())
                    .set(OrderEntity::getOrderStatus, this.getOrderSuccessStatus())
                    .set(OrderEntity::getUpdateBy, baseOrderDTO.getCreateBy())
                    .set(OrderEntity::getUpdateTime, LocalDateTime.now())
                    .update();
            //0元订单生成权益
            OrderStrategy orderStrategy = orderStrategyContext.buildTradeType(baseOrderDTO.getTradeType());
            if (Objects.nonNull(orderStrategy)) {
                orderStrategy.processAddRight(baseOrderDTO.getOrderTradeCode());
            }
        }
        return isProcessZeroOrder;
    }

    public String getOrderSuccessStatus() {
        return CommonConstant.DICT_ORDER_STATUS_PAID_ALL;
    }

    protected boolean supportProcessZeroOrder(BaseOrderDTO baseOrderDTO) {
        Integer orderRealTotalAmount = baseOrderDTO.getRealTotalAmount();
        if (Objects.nonNull(orderRealTotalAmount) && orderRealTotalAmount == 0) {
            String orderTradeCode = baseOrderDTO.getOrderTradeCode();
            OrderTradeEntity orderTradeDO = orderTradeMapper.lambdaQuery()
                    .select(OrderTradeEntity::getRealTotalAmount, OrderTradeEntity::getCode, OrderTradeEntity::getTradeStatus)
                    .eq(OrderTradeEntity::getCode, orderTradeCode)
                    .one();
            //交易单不能为空
            if (Objects.nonNull(orderTradeDO)) {
                //交易单实际支付金额
                Integer realTotalAmount = orderTradeDO.getRealTotalAmount();
                //表示金额为0且状态为支付完成的状态，需要更新
                return (Objects.nonNull(realTotalAmount) && realTotalAmount == 0
                        && CommonConstant.DICT_ORDER_TRADE_STATUS_BE_PAID.equals(orderTradeDO.getTradeStatus()));
            }
        }
        return false;
    }

    public Integer addOrderTrade(List<OrderEntity> orders, String tradeCode) {
        if (org.springframework.util.CollectionUtils.isEmpty(orders)) {
            return null;
        }
        OrderTradeEntity trade = CopierCopyUtils.convertTo(orders.get(0), OrderTradeEntity.class);
        trade.setCode(tradeCode);
        trade.setTradeStatus(CommonConstant.DICT_ORDER_TRADE_STATUS_BE_PAID);
        trade.setFailStatus(CommonConstant.DICT_ORDER_TRADE_FAIL_STATUS_NORMAL);
        // 如果交易单支付状态为空的情况，默认为当前状态
        if (Objects.isNull(trade.getTradeDate())) {
            trade.setTradeDate(LocalDateTime.now());
        }
        this.sumTradeAmount(trade, orders);
        //默认为未分摊
        orderTradeMapper.save(trade);
        // 发送订单取消延迟队列的消息
        //this.sendOrderCancelQueueMessage(orders,tradeCode);
        return trade.getUnpaidTotalAmount();
    }

    public void sumTradeAmount(OrderTradeEntity trade, List<OrderEntity> orders) {
        AtomicInteger dueTotalAmount = new AtomicInteger(0);
        AtomicInteger realTotalAmount = new AtomicInteger(0);
        AtomicInteger discountsTotalAmount = new AtomicInteger(0);
        AtomicInteger unpaidTotalAmount = new AtomicInteger(0);
        AtomicInteger paidTotalAmount = new AtomicInteger(0);
        for (OrderEntity order : orders) {
            dueTotalAmount.addAndGet(order.getDueTotalAmount());
            realTotalAmount.addAndGet(order.getRealTotalAmount());
            discountsTotalAmount.addAndGet(order.getDiscountsTotalAmount());
            unpaidTotalAmount.addAndGet(order.getUnpaidTotalAmount());
            paidTotalAmount.addAndGet(order.getPaidTotalAmount());
        }
        trade.setDueTotalAmount(dueTotalAmount.get());
        trade.setRealTotalAmount(realTotalAmount.get());
        trade.setDiscountsTotalAmount(discountsTotalAmount.get());
        trade.setUnpaidTotalAmount(unpaidTotalAmount.get());
        trade.setPaidTotalAmount(paidTotalAmount.get());
    }

    public String generateOrderCode(BaseOrderDTO baseOrderDTO) {
        return CodeGenerator.ORDER_CODE.getShortCode();
    }


    private OrderEntity addOrderDO(BaseOrderDTO orderDTO) {
        //校验订单编号是否存在
        // this.checkOrderCode(orderDTO);
        if (StringUtils.isBlank(orderDTO.getCode())) {
            orderDTO.setCode(this.generateOrderCode(orderDTO));
        }
        // 是否基于明细自动计算抬头金额
        if (orderDTO.getIsAutoCalculateOrderAmount()) {
            this.calculateOrderAmount(orderDTO);
        }

        OrderEntity orderDO = CopierCopyUtils.convertTo(orderDTO, OrderEntity.class);
        //设置默认状态
        if (StringUtils.isBlank(orderDO.getOrderStatus())) {
            orderDO.setOrderStatus(CommonConstant.DICT_ORDER_STATUS_TO_PAID);
            orderDTO.setOrderStatus(CommonConstant.DICT_ORDER_STATUS_TO_PAID);
        }
        if (Objects.isNull(orderDO.getTradeDate())) {
            orderDO.setTradeDate(LocalDateTime.now());
        }
        orderDO.setPayEndTime(
                LocalDateTime.now().plus(1800000L, ChronoUnit.MILLIS)
        );
        orderDO.setCreateBy(orderDTO.getCreateBy());
        //订单来源未指定时使用默认字典（小程序下单）
        if (StringUtils.isBlank(orderDO.getTradeSourceType())) {
            orderDO.setTradeSourceType(CommonConstant.DICT_TRADE_SOURCE_TYPE_DEFAULT);
            orderDTO.setTradeSourceType(CommonConstant.DICT_TRADE_SOURCE_TYPE_DEFAULT);
        }
        orderMapper.save(orderDO);
        return orderDO;
    }

    public void calculateOrderAmount(BaseOrderDTO orderDTO) {
        List<? extends BaseOrderDtlDTO> orderDtlDTOList = orderDTO.getOrderDtlDTOList();

        if (CollectionUtils.isNotEmpty(orderDtlDTOList)) {
            AtomicInteger dueTotalAmount = new AtomicInteger(0);
            AtomicInteger realTotalAmount = new AtomicInteger(0);
            AtomicInteger discountsTotalAmount = new AtomicInteger(0);
            orderDtlDTOList.stream()
                    .filter(Objects::nonNull)
                    .forEach(
                            item -> {
                                item.setDueTotalAmount(item.getBuyNum() * item.getUnitPrice());
                                item.setRealTotalAmount(item.getBuyNum() * item.getBuyPrice());
                                item.setDiscountsTotalAmount(item.getDueTotalAmount() - item.getRealTotalAmount());
                                dueTotalAmount.addAndGet(item.getDueTotalAmount());
                                discountsTotalAmount.addAndGet(item.getDiscountsTotalAmount());
                                realTotalAmount.addAndGet(item.getRealTotalAmount());
                                item.setUnpaidTotalAmount(item.getRealTotalAmount());
                                item.setBuyerCustomerCode(orderDTO.getBuyerCustomerCode());
                                item.setBuyerCustomerUserId(orderDTO.getBuyerCustomerUserId());
                            }
                    );
            orderDTO.setDueTotalAmount(dueTotalAmount.get());
            orderDTO.setRealTotalAmount(realTotalAmount.get());
            orderDTO.setDiscountsTotalAmount(discountsTotalAmount.get());
            orderDTO.setUnpaidTotalAmount(orderDTO.getRealTotalAmount());
        }

    }

    //生成订单编码
    public String generateOrderDtlCode() {
        return CodeGenerator.ORDER_DTL_CODE.getShortCode();
    }

    public static boolean isGtZeroInteger(Integer souece) {
        return Objects.nonNull(souece) && souece > 0;
    }

    protected List<? extends BaseOrderDtlDTO> addOrderDtl(OrderEntity orderDO, BaseOrderDTO orderDTO) {
        List<? extends BaseOrderDtlDTO> orderDtlDTOList = orderDTO.getOrderDtlDTOList();
        if (CollectionUtils.isNotEmpty(orderDtlDTOList)) {
            Long userId = orderDO.getCreateBy();
            String orderCode = orderDO.getCode();
            //订单明细
            List<OrderDtlEntity> orderDtlDOList = orderDtlDTOList.stream().map(item -> {
                item.setOrderCode(orderCode);
                if (StringUtils.isBlank(item.getCode())) {
                    item.setCode(this.generateOrderDtlCode());
                }
                item.setCreateBy(userId);
                item.setBuyerCustomerCode(orderDO.getBuyerCustomerCode());
                item.setBuyerCustomerUserId(orderDO.getBuyerCustomerUserId());
                item.setOrderTradeCode(orderDO.getOrderTradeCode());
                //如果金额为0，可退款数量默认为购买数量
                if (!isGtZeroInteger(item.getRealTotalAmount())) {
                    item.setRefundNum(item.getBuyNum());
                }

                return CopierCopyUtils.convertTo(item, OrderDtlEntity.class);
            }).collect(Collectors.toList());
            orderDtlMapper.insertBatchSomeColumn(orderDtlDOList);
        }
        return orderDtlDTOList;
    }


    protected AddOrderReturnDTO buildProcessResultDto(BaseOrderDTO orderDTO) {
        // 返回格式构建，这里结构如果觉得奇怪，一切皆为历史原因
        // 本来想改掉这个返回结果，但关联地方太多，时间关系，为了最大限度的兼容而保持原来的方式
        AddOrderReturnDTO addOrderReturnDTO = new AddOrderReturnDTO();
        addOrderReturnDTO.setOrderTradeCode(orderDTO.getOrderTradeCode());
        addOrderReturnDTO.setUnpaidTotalAmount(orderDTO.getUnpaidTotalAmount());

        OrderDetailDTO orderDetailDTO = new OrderDetailDTO();
        orderDetailDTO.setOrderCode(orderDTO.getCode());
        orderDetailDTO.setTradeType(orderDTO.getTradeType());
        orderDetailDTO.setTradeDate(orderDTO.getTradeDate());
        List<OrderDtlDetailResp> collect = orderDTO.getOrderDtlDTOList().stream().map(item -> {
            OrderDtlDetailResp orderDtlDetailResp =
                    CopierCopyUtils.convertTo(item, OrderDtlDetailResp.class);
            orderDtlDetailResp.setOrderDtlCode(item.getCode());
            return orderDtlDetailResp;
        }).collect(Collectors.toList());
        orderDetailDTO.setOrderDtlCodes(collect);
        addOrderReturnDTO.setOrderDetail(Collections.singletonList(orderDetailDTO));
        return addOrderReturnDTO;
    }


    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(CancelOrderReq cancelOrderReq) {
        log.info("取消订单请求参数：{}", JSON.toJSONString(cancelOrderReq));
        String locked = redisCacheService.getKey(String.format(CommonConstant.ORDER_PAY_LOCK_KEY, cancelOrderReq.getOrderTradeCode()),
                String.class);
        if (StringUtils.isNotBlank(locked)) {
            //订单被锁住了
            throw new BizException("当前订单已支付，系统正快马加鞭处理中，不能取消或继续支付哦！");
        }
        OrderTradeEntity tradeDO = orderTradeMapper.lambdaQuery()
                .select(OrderTradeEntity::getFailStatus)
                .eq(OrderTradeEntity::getCode, cancelOrderReq.getOrderTradeCode())
                .one();
        if (CommonConstant.DICT_ORDER_TRADE_FAIL_STATUS_ABNORMAL.equals(tradeDO.getFailStatus())) {
            log.debug("当前订单异常，无法取消，请联系工作人员！，orderTradeCode:{}", cancelOrderReq.getOrderTradeCode());
            throw new BizException("当前订单异常，无法取消，请联系工作人员！");
        }
        List<OrderEntity> orderDO = orderMapper.lambdaQuery()
                .select(OrderEntity::getOrderStatus, OrderEntity::getTradeType)
                .eq(OrderEntity::getOrderTradeCode, cancelOrderReq.getOrderTradeCode())
                .in(OrderEntity::getOrderStatus, CommonConstant.DICT_ORDER_STATUS_TO_PAID)
                .list();
        //订单状态必须为待支付状态或待修改状态才可以进行取消
        if (org.springframework.util.CollectionUtils.isEmpty(orderDO)) {
            throw new BizException("当前订单状态不允许取消！");
        }
        log.info("订单取消订单状态：{}", JSON.toJSONString(orderDO));
       /* String tradeType = orderDO.get(0).getTradeType();
        String orderStatus = orderDO.get(0).getOrderStatus();*/

       /* String subOrderStatus;
        String cancelType;
        if (cancelOrderDTO.getCancelSourceType().equals(CommonConstant.DICT_ORDER_CANCEL_SOURCE_TYPE_INITIATIVE)) {
            cancelType = CommonConstant.ORDER_STATUS_CHANGE_TITLE_REVIEW_INITIATIVE_CANCEL;
            subOrderStatus = CommonConstant.DICT_SUB_ORDER_STATUS_INITIATIVE;
        } else {
            subOrderStatus = CommonConstant.DICT_SUB_ORDER_STATUS_PASSIVE;
            cancelType = CommonConstant.ORDER_STATUS_CHANGE_TITLE_REVIEW_PASSIVE_CANCEL;
        }*/
        //修改订单状态为已取消
        orderMapper.lambdaUpdate()
                .set(OrderEntity::getOrderStatus, CommonConstant.DICT_ORDER_STATUS_CANCEL)
                .set(OrderEntity::getUpdateBy, cancelOrderReq.getUserId())
                .set(OrderEntity::getCancelReason, cancelOrderReq.getCancelReason())
                .set(OrderEntity::getCancelRemarks, cancelOrderReq.getCancelRemark())
                .set(OrderEntity::getUpdateTime, LocalDateTime.now())
                .eq(OrderEntity::getOrderTradeCode, cancelOrderReq.getOrderTradeCode())
                .update();
        orderTradeMapper.lambdaUpdate()
                .set(OrderTradeEntity::getTradeStatus, CommonConstant.DICT_ORDER_TRADE_STATUS_FAIL)
                .set(OrderTradeEntity::getUpdateBy, cancelOrderReq.getUserId())
                .set(OrderTradeEntity::getUpdateTime, LocalDateTime.now())
                .eq(OrderTradeEntity::getCode, cancelOrderReq.getOrderTradeCode())
                .update();
        // 修改待支付凭证状态
        orderTradeDtlMapper.lambdaUpdate()
                .set(OrderTradeDtlEntity::getPayStatus, CommonConstant.DICT_ORDER_TRADE_DTL_FAIL)
                .eq(OrderTradeDtlEntity::getPayStatus, CommonConstant.DICT_ORDER_TRADE_DTL_UNPAY)
                .set(OrderTradeDtlEntity::getUpdateBy, cancelOrderReq.getUserId())
                .set(OrderTradeDtlEntity::getUpdateTime, LocalDateTime.now())
                .eq(OrderTradeDtlEntity::getOrderTradeCode, cancelOrderReq.getOrderTradeCode())
                .update();
        return Boolean.TRUE;
    }

    /**
     * 自动取消付款截止时间已到的待支付交易单
     * <p>
     * 查询 t_order_trade 中满足以下条件的交易单（抬头），逐笔调用 {@link #cancelOrder(CancelOrderReq)} 取消：
     * <ul>
     *     <li>pay_end_time &lt;= 当前时间（已到付款截止时间）</li>
     *     <li>trade_status = 待支付</li>
     *     <li>fail_status = 正常</li>
     * </ul>
     * 每笔交易单独立事务处理，单笔失败（如订单已被支付、状态不允许取消）不影响其他交易单。
     *
     * @return 成功取消的交易单数量
     * @author cc
     * @date 2026/9/16 15:00
     */
    public int cancelExpiredUnpaidTradeOrder(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<String> expiredTradeCodes = orderTradeMapper.lambdaQuery()
                .select(OrderTradeEntity::getCode)
                .le(OrderTradeEntity::getPayEndTime, now)
                .eq(OrderTradeEntity::getTradeStatus, CommonConstant.DICT_ORDER_TRADE_STATUS_BE_PAID)
                .eq(OrderTradeEntity::getFailStatus, CommonConstant.DICT_ORDER_TRADE_FAIL_STATUS_NORMAL)
                .list()
                .stream()
                .map(OrderTradeEntity::getCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(expiredTradeCodes)) {
            log.info("超时未支付交易单自动取消：无满足条件的交易单，当前时间：{}", now);
            return 0;
        }
        log.info("超时未支付交易单自动取消：待取消{}笔，{}", expiredTradeCodes.size(), expiredTradeCodes);
        int successCount = 0;
        for (String tradeCode : expiredTradeCodes) {
            try {
                CancelOrderReq cancelOrderReq = new CancelOrderReq();
                cancelOrderReq.setOrderTradeCode(tradeCode);
                cancelOrderReq.setCancelRemark(AUTO_CANCEL_REASON_PAY_TIMEOUT);
                // false 表示按“非异常订单”处理，异常状态的交易单不允许被取消
                //cancelOrderReq.setFailStatus(Boolean.FALSE);
                cancelOrderReq.setUserId(userId);
                // 通过自身代理调用，保证每笔交易单在独立事务中执行
                self.cancelOrder(cancelOrderReq);
                successCount++;
            } catch (BizException e) {
                log.warn("超时未支付交易单自动取消跳过，orderTradeCode:{}，原因：{}", tradeCode, e.getMessage());
            } catch (Exception e) {
                log.error("超时未支付交易单自动取消异常，orderTradeCode:{}", tradeCode, e);
            }
        }
        log.info("超时未支付交易单自动取消完成，共{}笔，成功{}笔，失败{}笔",
                expiredTradeCodes.size(), successCount, expiredTradeCodes.size() - successCount);
        return successCount;
    }

    /**
     * @param
     * @return {@link List<GetPaymentModeListResp>}
     * @description:
     * @author cc
     * @date 2026/9/14 10:37
     */
    public List<GetPaymentModeListResp> getPaymentModeList() {
        List<GetPaymentModeListResp> paymentModeList = paymentConfigMapper.getPaymentModeList();
        return paymentModeList;
    }


    /**
     * 关闭订单：仅已支付订单允许关闭，关闭订单的同时关闭对应的线上课程权益
     *
     * @param closeOrderReq 关闭订单请求参数，按交易单号关闭
     * @return {@link Boolean} 是否有订单被关闭
     * @author cc
     * @date 2026/9/16 14:30
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean closeOrder(CloseOrderReq closeOrderReq) {
        log.info("关闭订单请求参数：{}", JSON.toJSONString(closeOrderReq));
        if (Objects.isNull(closeOrderReq) || CollectionUtils.isEmpty(closeOrderReq.getOrderTradeCodeList())) {
            return Boolean.FALSE;
        }
        List<OrderEntity> orderList = orderMapper.lambdaQuery()
                .select(OrderEntity::getCode, OrderEntity::getOrderStatus, OrderEntity::getOrderTradeCode, OrderEntity::getBuyerCustomerCode)
                .in(OrderEntity::getOrderTradeCode, closeOrderReq.getOrderTradeCodeList())
                .eq(OrderEntity::getOrderStatus, CommonConstant.DICT_ORDER_STATUS_PAID_ALL)
                .list();
        if (CollectionUtils.isEmpty(orderList)) {
            log.info("未查询到交易单对应的订单，orderTradeCodeList:{}", closeOrderReq.getOrderTradeCodeList());
            return Boolean.FALSE;
        }
        //只处理已支付状态的订单，非已支付状态的订单不做任何变更
        List<String> paidOrderCodes = orderList.stream()
                .filter(e -> CommonConstant.DICT_ORDER_STATUS_PAID_ALL.equals(e.getOrderStatus()))
                .map(OrderEntity::getCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(paidOrderCodes)) {
            log.info("订单非已支付状态，无需关闭，orderTradeCodeList:{}", closeOrderReq.getOrderTradeCodeList());
            return Boolean.FALSE;
        }
        List<String> orderTradeCodeList = orderList.stream()
                .map(OrderEntity::getOrderTradeCode)
                .filter(StringUtils::isNotBlank)
                .toList();
        Long userId = closeOrderReq.getUserId();
        LocalDateTime now = LocalDateTime.now();
        //修改订单状态为已关闭
        orderMapper.lambdaUpdate()
                .in(OrderEntity::getCode, paidOrderCodes)
                .eq(OrderEntity::getOrderStatus, CommonConstant.DICT_ORDER_STATUS_PAID_ALL)
                .set(OrderEntity::getOrderStatus, CommonConstant.DICT_ORDER_STATUS_CLOSED)
                .set(OrderEntity::getUpdateBy, userId)
                .set(OrderEntity::getUpdateTime, now)
                .set(StringUtils.isNotBlank(closeOrderReq.getCloseRemark()), OrderEntity::getCancelRemarks, closeOrderReq.getCloseRemark())
                .update();
        orderTradeMapper.lambdaUpdate()
                .set(OrderTradeEntity::getTradeStatus, CommonConstant.DICT_ORDER_TRADE_STATUS_FAIL)
                .set(OrderTradeEntity::getUpdateBy, closeOrderReq.getUserId())
                .set(OrderTradeEntity::getUpdateTime, LocalDateTime.now())
                .in(OrderTradeEntity::getCode, orderTradeCodeList)
                .update();
        //关闭订单对应的线上课程权益
        customerOnlineStudyMapper.lambdaUpdate()
                .in(CustomerOnlineStudyEntity::getEquitySourceCode, paidOrderCodes)
                .ne(CustomerOnlineStudyEntity::getStatus, CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_CLOSED)
                .set(CustomerOnlineStudyEntity::getStatus, CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_CLOSED)
                .set(CustomerOnlineStudyEntity::getUpdateBy, userId)
                .set(CustomerOnlineStudyEntity::getUpdateTime, now)
                .update();
        log.info("关闭订单完成，已关闭订单：{}", paidOrderCodes);
        return Boolean.TRUE;
    }

    /**
     * 查询线上课程订单
     *
     * @param req
     * @return
     */
    public IPage<GetOnlineOrderPageResp> getOnlineOrderPage(GetOnlineOrderPageReq req) {
        IPage<GetOnlineOrderPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(GetOnlineOrderPageResp.class, "o.id");
        params.put("tradeDateStart", timestampToLocalDateTime(req.getTradeDateStart()));
        params.put("tradeDateEnd", timestampToLocalDateTime(req.getTradeDateEnd()));

        IPage<GetOnlineOrderPageDTO> onlineOrderPage = orderMapper.getOnlineOrderPage(page, params);
        List<GetOnlineOrderPageDTO> records = onlineOrderPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return new Page<>();
        }
        Set<String> customerCodeSet = new HashSet<>();
        Set<Long> updateBySet = new HashSet<>();
        List<String> orderCodeList = new ArrayList<>();
        if (Objects.nonNull(req.getUserId())) {
            updateBySet.add(req.getUserId());
        }
        records.forEach(t -> {
            orderCodeList.add(t.getOrderCode());
            if (StringUtils.isNotBlank(t.getCustomerCode())) {
                customerCodeSet.add(t.getCustomerCode());
            }
            if (StringUtils.isNotBlank(t.getShareCustomerCode())) {
                customerCodeSet.add(t.getShareCustomerCode());
            }
            if (CommonConstant.DICT_ORDER_STATUS_CLOSED.equals(t.getOrderStatus()) && Objects.nonNull(t.getUpdateBy())) {
                updateBySet.add(t.getUpdateBy());
            }
        });
        Map<String, CustomerInfoView> customerMap = this.getCustomerInfoMap(new ArrayList<>(customerCodeSet));
        Map<Long, String> userNameMap = this.getUserNameMap(new ArrayList<>(updateBySet));
        //批量获取订单备注
        List<OrderSellerRemarksDO> orderSellerRemarksDOList = orderSellerRemarksMapper.batchSelectOrderRemarks(orderCodeList, req.getUserId(), Boolean.TRUE);

        Map<String, List<OrderSellerRemarksDO>> orderSellerRemarksMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(orderSellerRemarksDOList)) {
            orderSellerRemarksMap = orderSellerRemarksDOList.stream().collect(Collectors.groupingBy(OrderSellerRemarksDO::getOrderCode));
        }
        Map<String, List<OrderSellerRemarksDO>> finalOrderSellerRemarksMap = orderSellerRemarksMap;
        return onlineOrderPage.convert(item -> {
            GetOnlineOrderPageResp onlineOrderResp = CopierCopyUtils.convertTo(item, GetOnlineOrderPageResp.class);
            // 下单人信息
            CustomerInfoView customerInfo = customerMap.get(item.getCustomerCode());
            if (Objects.nonNull(customerInfo)) {
                onlineOrderResp.setName(customerInfo.getName());
                onlineOrderResp.setMobile(customerInfo.getPhone());
                onlineOrderResp.setHeadImg(customerInfo.getHeadImg());
            }
            // 分享人信息
            CustomerInfoView shareCustomerInfo = customerMap.get(item.getShareCustomerCode());
            if (Objects.nonNull(shareCustomerInfo)) {
                onlineOrderResp.setShareCustomerName(shareCustomerInfo.getName());
            }
            // 已关闭订单：备注展示"操作人 操作时间 备注"
            if (CommonConstant.DICT_ORDER_STATUS_CLOSED.equals(onlineOrderResp.getOrderStatus())
                    && StringUtils.isNotBlank(item.getCancelRemarks())
                    && MapUtils.isNotEmpty(userNameMap)) {
                String customerName = userNameMap.get(item.getUpdateBy());
                onlineOrderResp.setCancelRemarks((Objects.nonNull(customerName) ? customerName : "")
                        .concat(GlobalConstant.Symbol.SPACE)
                        .concat(DateUtil.localDateToString(item.getGmtModified(), DateUtil.PATTERN_DATETIME))
                        .concat(GlobalConstant.Symbol.SPACE).concat(item.getCancelRemarks()));
            }

            // 设置备注
            if (MapUtils.isNotEmpty(finalOrderSellerRemarksMap) && CollectionUtils.isNotEmpty(finalOrderSellerRemarksMap.get(item.getOrderCode()))) {
                List<OrderSellerRemarksDTO> sellerRemarksList = finalOrderSellerRemarksMap.get(item.getOrderCode()).stream()
                        .map(remark -> {
                            OrderSellerRemarksDTO remarksDTO = CopierCopyUtils.convertTo(remark, OrderSellerRemarksDTO.class);
                            if (MapUtils.isNotEmpty(userNameMap)) {
                                remarksDTO.setCreateByName(userNameMap.get(req.getUserId()));
                            }
                            return remarksDTO;
                        })
                        .collect(Collectors.toList());
                onlineOrderResp.setOrderRemarkList(sellerRemarksList);
            }
            return onlineOrderResp;
        });
    }

    /**
     * 根据客户code列表获取客户信息Map
     *
     * @param customerCodes 客户code列表
     * @return key为客户code，value为客户信息
     */
    private Map<String, CustomerInfoView> getCustomerInfoMap(List<String> customerCodes) {
        if (CollectionUtils.isEmpty(customerCodes)) {
            return Collections.emptyMap();
        }
        List<String> validCustomerCodes = customerCodes.stream()
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(validCustomerCodes)) {
            return Collections.emptyMap();
        }
        List<CustomerInfoView> customerInfoList = customerExtendMapper.getCustomerInfoByCodes(validCustomerCodes);
        if (CollectionUtils.isEmpty(customerInfoList)) {
            return Collections.emptyMap();
        }
        return customerInfoList.stream()
                .filter(e -> StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(CustomerInfoView::getCode, e -> e, (k1, k2) -> k1));
    }

    /**
     * 根据用户ID列表获取用户姓名Map
     *
     * @param userIds 用户ID列表
     * @return key为用户ID，value为用户姓名
     */
    private Map<Long, String> getUserNameMap(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<Long> validUserIds = userIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(validUserIds)) {
            return Collections.emptyMap();
        }
        List<SystemUserDTO> userList = apiUserService.getUserInfoByUserIds(validUserIds);
        if (CollectionUtils.isEmpty(userList)) {
            return Collections.emptyMap();
        }
        return userList.stream()
                .filter(e -> Objects.nonNull(e.getUserId()) && StringUtils.isNotBlank(e.getUserName()))
                .collect(Collectors.toMap(SystemUserDTO::getUserId, SystemUserDTO::getUserName, (k1, k2) -> k1));
    }

    public List<ExportOnlineOrderPageResp> exportOnlineOrderPage(GetOnlineOrderPageReq req) {
        req.setPageSize(10000L);
        req.setPageNum(1L);
        List<GetOnlineOrderPageResp> pageResps = getOnlineOrderPage(req).getRecords();
        if (CollectionUtils.isEmpty(pageResps)) {
            return Collections.emptyList();
        }
        return pageResps.stream().map(e -> {
            ExportOnlineOrderPageResp orderPageResp = CopierCopyUtils.convertTo(e, ExportOnlineOrderPageResp.class);
            // 订单状态：字典code -> 字典名称
            orderPageResp.setOrderStatus(systemCacheService.getDictNameByCode(e.getOrderStatus()));
            // 订单明细：线上课程编码、名称、购买数量、售卖价格，多个以";"拼接
            if (CollectionUtils.isNotEmpty(e.getOnlineOrderDto())) {
                orderPageResp.setOnlineStudyCode(e.getOnlineOrderDto().stream()
                        .map(OnlineOrderDTO::getProductCode).collect(Collectors.joining(";")));
                orderPageResp.setTitle(e.getOnlineOrderDto().stream()
                        .map(OnlineOrderDTO::getProductName).collect(Collectors.joining(";")));
                orderPageResp.setBuyNum(e.getOnlineOrderDto().stream()
                        .filter(o -> Objects.nonNull(o.getBuyNum()))
                        .mapToInt(OnlineOrderDTO::getBuyNum).sum());
                orderPageResp.setBuyPrice(e.getOnlineOrderDto().stream()
                        .filter(o -> Objects.nonNull(o.getUnitPrice()))
                        .map(o -> new BigDecimal(o.getUnitPrice())
                                .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toPlainString())
                        .collect(Collectors.joining(";")));
            }
            // 实付金额：分 -> 元
            if (Objects.nonNull(e.getRealTotalAmount())) {
                orderPageResp.setRealTotalAmount(new BigDecimal(e.getRealTotalAmount())
                        .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).doubleValue());
            }
            // 下单时间
            if (Objects.nonNull(e.getTradeDate())) {
                orderPageResp.setTradeDate(e.getTradeDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }

            if (CollectionUtils.isNotEmpty(e.getOrderRemarkList())) {
                orderPageResp.setRemarks(e.getOrderRemarkList().stream().map(OrderSellerRemarksDTO::getContent).collect(Collectors.joining(";")));
            }
            return orderPageResp;
        }).collect(Collectors.toList());
    }

    public Boolean addBuyerRemarks(AddBuyerRemarksReq req) {
        OrderEntity order = orderMapper.lambdaQuery()
                .select(OrderEntity::getOrderTradeCode, OrderEntity::getOrderStatus)
                .eq(OrderEntity::getCode, req.getOrderCode()).one();
        OrderSellerRemarksDO remarksDO = new OrderSellerRemarksDO();
        remarksDO.setOrderTradeCode(order.getOrderTradeCode());
        remarksDO.setOrderCode(req.getOrderCode());
        remarksDO.setContent(req.getBuyerRemarks());
        remarksDO.setCreateBy(req.getUserId());
        remarksDO.setCreateTime(LocalDateTime.now());
        return orderSellerRemarksMapper.save(remarksDO);
    }

    /**
     * 修改买家备注
     *
     * @param req 备注id、订单号、备注内容
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateBuyerRemarks(AddBuyerRemarksReq req) {
        if (StringUtils.isNotBlank(req.getBuyerRemarks()) && req.getBuyerRemarks().length() > 512) {
            throw new BizException("备注内容长度不可以超过512个字符");
        }
        OrderSellerRemarksDO remarksDO = orderSellerRemarksMapper.selectById(req.getOrderRemarkId());
        if (Objects.isNull(remarksDO)) {
            throw new BizException("根据订单备注id查询结果为空");
        }
        remarksDO.setOrderCode(req.getOrderCode());
        remarksDO.setContent(req.getBuyerRemarks());
        remarksDO.setUpdateBy(req.getUserId());
        remarksDO.setUpdateTime(LocalDateTime.now());
        orderSellerRemarksMapper.updateById(remarksDO);
        return Boolean.TRUE;
    }

    /**
     * 删除买家备注（逻辑删除）
     *
     * @param req 备注id、订单号
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteBuyerRemarks(DelelteBuyerRemarksReq req) {
        orderSellerRemarksMapper.lambdaUpdate()
                .set(OrderSellerRemarksDO::getDeleted, GlobalConstant.Number.ONE_INT)
                .set(OrderSellerRemarksDO::getUpdateBy, req.getUserId())
                .eq(OrderSellerRemarksDO::getId, req.getOrderRemarkId())
                .update();
        return Boolean.TRUE;
    }

    public GetOnlineOrderDetailResp getOnlineOrderDetail(CodeRequest req) {
        GetOnlineOrderDetailDTO dto = orderMapper.getOnlineOrderDetail(req.getCode());
        //字典
        dto.setTradeTypeName(systemCacheService.getDictNameByCode(dto.getTradeType()));
        dto.setTradeSourceTypeName(systemCacheService.getDictNameByCode(dto.getTradeTerminal()) + systemCacheService.getDictNameByCode(dto.getTradeSourceType()));
        dto.setOrderStatusName(systemCacheService.getDictNameByCode(dto.getOrderStatus()));
        //订单明细
        if (CollectionUtils.isNotEmpty(dto.getOnlineOrderDto())) {
            dto.setOnlineOrderDto(new ArrayList<>(dto.getOnlineOrderDto().stream()
                    .collect(Collectors.toMap(OnlineOrderDTO::getProductCode, Function.identity(), (v1, v2) -> v1))
                    .values()));
            dto.getOnlineOrderDto().forEach(dtl -> {
                dtl.setProductImg(dtl.getProductImg());
                dtl.setSubProductTypeName(systemCacheService.getDictNameByCode(dtl.getSubProductType()));
            });
        }
        //客户
        Map<String, CustomerInfoView> customerMap = this.getCustomerInfoMap(Collections.singletonList(dto.getBuyerCustomerCode()));
        if (MapUtils.isNotEmpty(customerMap) && customerMap.containsKey(dto.getBuyerCustomerCode())) {
            dto.setName(customerMap.get(dto.getBuyerCustomerCode()).getName());
            dto.setMobile(customerMap.get(dto.getBuyerCustomerCode()).getPhone());
        }
        if (CollectionUtils.isNotEmpty(dto.getOrderTradeDto())) {
            dto.getOrderTradeDto().forEach(payment -> {
                payment.setPayTime(timestampToLocalDateTime(payment.getPaySeqNo()));
                payment.setTradeTerminalName(systemCacheService.getDictNameByCode(payment.getTradeTerminal()));
                payment.setPaymentModeTypeName(systemCacheService.getDictNameByCode(payment.getPaymentModeType()));
                payment.setPayStatusName(systemCacheService.getDictNameByCode(payment.getPayStatus()));
                payment.setImgVoucher(payment.getImgVoucher());
            });
            dto.setSumAmount(dto.getRealTotalAmount());
        }
        GetOnlineOrderDetailResp resp = CopierCopyUtils.convertTo(dto, GetOnlineOrderDetailResp.class);
        return resp;
    }

    @Override
    public Boolean isMatchTradeType(String tradeType) {
        return CommonConstant.DICT_TRADE_TYPE_ONLINE_STUDY_BUY.equals(tradeType);
    }

    @Override
    public Boolean processAddRight(String orderTradeCode) {
        OrderEntity order = orderMapper.lambdaQuery()
                .eq(OrderEntity::getOrderTradeCode, orderTradeCode).one();
        OrderDtlEntity orderDtlEntity = orderDtlMapper.lambdaQuery().eq(OrderDtlEntity::getOrderCode, order.getCode()).one();
        //生成权益
        CustomerOnlineStudyEntity customerOnlineStudyEntity = new CustomerOnlineStudyEntity();
        customerOnlineStudyEntity.setCode(CodeGenerator.CUSTOMER_ONLINE_STUDY_CODE.getCode());
        customerOnlineStudyEntity.setBuyerCustomerCode(order.getBuyerCustomerCode());
        customerOnlineStudyEntity.setBuyerCustomerUserId(order.getBuyerCustomerUserId());
        customerOnlineStudyEntity.setEquityCustomerCode(order.getBuyerCustomerCode());
        customerOnlineStudyEntity.setEquityCustomerUserId(order.getBuyerCustomerUserId());
        customerOnlineStudyEntity.setOnlineStudyCode(orderDtlEntity.getProductCode());
        customerOnlineStudyEntity.setOnlineStudyTitle(orderDtlEntity.getProductName());
        customerOnlineStudyEntity.setIsEquityExpire(CommonConstant.NO);
        customerOnlineStudyEntity.setStatus(CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_ACTIVATED);
        customerOnlineStudyEntity.setEquitySourceCode(order.getCode());
        customerOnlineStudyEntity.setEquitySourceType(CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_EQUITY_SOURCE_BUY);
        customerOnlineStudyEntity.setCreateBy(order.getCreateBy());
        customerOnlineStudyEntity.setOrderDtlCode(orderDtlEntity.getCode());
        return customerOnlineStudyMapper.insert(customerOnlineStudyEntity) > 0;
    }

    public GetOnlineOrderTotalResp getOnlineOrderTotal(GetOnlineOrderPageReq req) {
        Map<String, Object> params = req.toBeanMap(GetOnlineOrderTotalResp.class, "o.id");
        params.put("tradeDateStart", timestampToLocalDateTime(req.getTradeDateStart()));
        params.put("tradeDateEnd", timestampToLocalDateTime(req.getTradeDateEnd()));
        GetOnlineOrderTotalDTO onlineOrderTotal = orderMapper.getOnlineOrderTotal(params);
        return CopierCopyUtils.convertTo(onlineOrderTotal, GetOnlineOrderTotalResp.class);
    }
}

