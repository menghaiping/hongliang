package com.yoao.plugin.hl.service.payment;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.dto.PaymentResultDTO;
import com.yoao.boot.pay.entity.OrderTradeDtlEntity;
import com.yoao.boot.pay.entity.PaymentLogEntity;
import com.yoao.boot.pay.request.PayNotifyEntity;
import com.yoao.boot.pay.request.PayReq;
import com.yoao.boot.pay.response.PayResp;
import com.yoao.boot.pay.response.Response;
import com.yoao.boot.pay.service.OrderTradeDtlService;
import com.yoao.boot.pay.service.PayService;
import com.yoao.boot.pay.service.impl.PayServiceContext;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.payment.AddOrderTradeDtlAndPayReq;
import com.yoao.plugin.hl.dto.payment.AddOrderTradeDtlReq;
import com.yoao.plugin.hl.dto.payment.PaymentNotifyReq;
import com.yoao.plugin.hl.entity.order.OrderDtlEntity;
import com.yoao.plugin.hl.entity.order.OrderEntity;
import com.yoao.plugin.hl.entity.payment.OrderTradeEntity;
import com.yoao.plugin.hl.mapper.onlineStudy.CustomerOnlineStudyMapper;
import com.yoao.plugin.hl.mapper.order.OrderDtlMapper;
import com.yoao.plugin.hl.mapper.order.OrderMapper;
import com.yoao.plugin.hl.mapper.payment.OrderTradeDtlMapper;
import com.yoao.plugin.hl.mapper.payment.OrderTradeMapper;
import com.yoao.plugin.hl.mapper.payment.PaymentLogMapper;
import com.yoao.plugin.hl.service.order.OrderStrategy;
import com.yoao.plugin.hl.service.order.OrderStrategyContext;
import com.yoao.plugin.hl.vo.payment.GetPaymentResultView;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * 订单支付明细service
 *
 * @author xl
 * @date 2020/12/15 10:00
 */
@Service
@Slf4j
public class OrderTradeDtlServiceImpl implements OrderTradeDtlService {
    @Autowired
    private OrderTradeDtlMapper orderTradeDtlMapper;
    @Autowired
    private OrderTradeMapper orderTradeMapper;
    @Autowired
    private RedisCacheService redisCacheService;
    @Autowired
    private PaymentLogMapper paymentLogMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDtlMapper orderDtlMapper;
    @Autowired
    @Lazy
    private PayServiceContext payServiceContext;
    @Autowired
    private CustomerOnlineStudyMapper customerOnlineStudyMapper;

    @Autowired
    private OrderStrategyContext orderStrategyContext;


    @Override
    public Boolean updateByCode(String code, String notifyParam, String outTradeNo) {
        return orderTradeDtlMapper.lambdaUpdate().eq(OrderTradeDtlEntity::getCode, code)
                .set(OrderTradeDtlEntity::getIsHavePaid, CommonConstant.YES)
                .set(OrderTradeDtlEntity::getNotifyParams, notifyParam)
                .set(OrderTradeDtlEntity::getOutTradeNo, outTradeNo)
                .set(OrderTradeDtlEntity::getUpdateTime, LocalDateTime.now())
                .update();
    }

    @Transactional(rollbackFor = Exception.class)
    public void paySuccessRefreshData(String tradeDtlCode, boolean isRrefreshDtl) {
        //更新交易单实际支付状态
        if (isRrefreshDtl) {
            orderTradeDtlMapper.lambdaUpdate().eq(OrderTradeDtlEntity::getCode, tradeDtlCode)
                    .set(OrderTradeDtlEntity::getIsHavePaid, CommonConstant.YES)
                    .set(OrderTradeDtlEntity::getUpdateTime, LocalDateTime.now())
                    .update();
        }
        //根据当前明细单查询对应的交易单抬头单号
        OrderTradeDtlEntity currOrderTradeDtlEntity = orderTradeDtlMapper.lambdaQuery()
                .select(OrderTradeDtlEntity::getOrderTradeCode, OrderTradeDtlEntity::getPaymentModeType,
                        OrderTradeDtlEntity::getUpdateBy)
                .eq(OrderTradeDtlEntity::getCode, tradeDtlCode).one();
        String orderTradeCode = currOrderTradeDtlEntity.getOrderTradeCode();
        OrderTradeEntity orderTradeEntity = orderTradeMapper.lambdaQuery().select(OrderTradeEntity::getRealTotalAmount, OrderTradeEntity::getPaidTotalAmount,
                        OrderTradeEntity::getRealPayStatus, OrderTradeEntity::getRealPayAmount)
                .eq(OrderTradeEntity::getCode, orderTradeCode).one();
        //查询已实际支付完成的交易明细单
        List<OrderTradeDtlEntity> orderTradeDtlEntityList = orderTradeDtlMapper.lambdaQuery()
                .select(OrderTradeDtlEntity::getCode, OrderTradeDtlEntity::getPayStatus, OrderTradeDtlEntity::getPayAmount)
                .eq(OrderTradeDtlEntity::getOrderTradeCode, orderTradeCode)
                //避免漏修改了  getIsHavePaid 加上  getPayStatus 确保都能查到全部已支付的明细
                .and(o -> o.eq(OrderTradeDtlEntity::getIsHavePaid, CommonConstant.YES)
                        .or().eq(OrderTradeDtlEntity::getPayStatus, CommonConstant.DICT_ORDER_TRADE_DTL_SUCCESS))
                .list();
        //当前对应的交易单抬头未全部支付的情况下，需要更新累计实际已支付金额和实际支付状态，用于业务逻辑处理和实际支付情况分离判断
        if (CollectionUtils.isNotEmpty(orderTradeDtlEntityList)) {
            Integer totalRealPayAmount = orderTradeDtlEntityList.stream().mapToInt(OrderTradeDtlEntity::getPayAmount).sum();
            if (totalRealPayAmount > 0) {
                orderTradeEntity.setRealPayAmount(totalRealPayAmount);
                //全部支付完成
                if (totalRealPayAmount >= orderTradeEntity.getRealPayAmount()) {
                    orderTradeEntity.setRealPayStatus(CommonConstant.DICT_ORDER_TRADE_REAL_PAY_STATUS_PAY_FINISH);
                } else { //部分支付完成
                    orderTradeEntity.setRealPayStatus(CommonConstant.DICT_ORDER_TRADE_REAL_PAY_STATUS_PART);
                }
                //更新实际状态
                orderTradeMapper.lambdaUpdate().eq(OrderTradeEntity::getCode, orderTradeCode)
                        .set(OrderTradeEntity::getRealPayAmount, totalRealPayAmount)
                        .set(OrderTradeEntity::getRealPayStatus, orderTradeEntity.getRealPayStatus())
                        .set(OrderTradeEntity::getUpdateTime, LocalDateTime.now())
                        .update();
            }
        }
    }

    /**
     * 保存当前交易单支付状态
     *
     * @param paymentResultDTO
     * @author oy
     */
    public void savePaymentResult(PaymentResultDTO paymentResultDTO) {
        String key = String.format(CommonConstant.ORDER_PAY_POLL_EXT_KEY, paymentResultDTO.getOrderTradeDtlCode());
        this.addPaymentResultOrderTradeCode(paymentResultDTO);
        redisCacheService.setKey(key, paymentResultDTO, 60 * 60, PaymentResultDTO.class);
    }


    @Override
    public void saveNxPaymentResult(PaymentResultDTO paymentResultDTO) {
        String key = String.format(CommonConstant.ORDER_PAY_POLL_EXT_KEY, paymentResultDTO.getOrderTradeDtlCode());
        this.addPaymentResultOrderTradeCode(paymentResultDTO);
        boolean result = redisCacheService.setNX(key, JSON.toJSONString(paymentResultDTO));
        if (result) {
            redisCacheService.expire(key, 60L * 60);
            log.debug("初始化轮训信息:{}", paymentResultDTO);
        }
    }

    /**
     * 添加orderTradeCode
     *
     * @param paymentResultDTO
     */
    private void addPaymentResultOrderTradeCode(PaymentResultDTO paymentResultDTO) {
        if (Objects.isNull(paymentResultDTO) || StringUtils.isBlank(paymentResultDTO.getOrderTradeDtlCode())
                || StringUtils.isNotBlank(paymentResultDTO.getOrderTradeCode())) {
            return;
        }
        OrderTradeDtlEntity orderTradeDtlEntity = orderTradeDtlMapper.lambdaQuery()
                .select(OrderTradeDtlEntity::getOrderTradeCode).eq(OrderTradeDtlEntity::getCode, paymentResultDTO.getOrderTradeDtlCode()).one();
        if (Objects.nonNull(orderTradeDtlEntity)) {
            paymentResultDTO.setOrderTradeCode(orderTradeDtlEntity.getOrderTradeCode());
        }
    }


    /**
     * 获取当前交易单支付结果
     *
     * @param codeRequest
     * @return
     */
    public GetPaymentResultView getPaymentResult(CodeRequest codeRequest) {
        String key = String.format(CommonConstant.ORDER_PAY_POLL_EXT_KEY, codeRequest.getCode());
        PaymentResultDTO resultDTO = this.getCachedPaymentResult(key);
        if (Objects.isNull(resultDTO)) {
            resultDTO = new PaymentResultDTO();
            resultDTO.setOrderTradeDtlCode(codeRequest.getCode());
        }
        String orderTradeCode = this.getOrderTradeCode(resultDTO.getOrderTradeCode(), codeRequest.getCode());
        if (StringUtils.isNotBlank(orderTradeCode)) {
            //订单被锁住5分钟没不能再次发起支付
            redisCacheService.setKey(String.format(CommonConstant.ORDER_PAY_LOCK_KEY, orderTradeCode), codeRequest.getCode(), 5 * 60);
        }
        return CopierCopyUtils.convertTo(resultDTO, GetPaymentResultView.class);
    }

    /**
     * 读取支付轮询缓存，兼容历史两种写入格式：
     * 1) savePaymentResult 写入的对象（带 @class 类型信息）
     * 2) saveNxPaymentResult 写入的 fastjson 字符串
     *
     * @param key 缓存key
     */
    private PaymentResultDTO getCachedPaymentResult(String key) {
        Object cacheValue = redisCacheService.getKey(key, Object.class);
        if (Objects.isNull(cacheValue)) {
            return null;
        }
        if (cacheValue instanceof PaymentResultDTO) {
            return (PaymentResultDTO) cacheValue;
        }
        try {
            if (cacheValue instanceof String) {
                return JSON.parseObject((String) cacheValue, PaymentResultDTO.class);
            }
            return JSON.parseObject(JSON.toJSONString(cacheValue), PaymentResultDTO.class);
        } catch (Exception e) {
            log.warn("支付轮询缓存解析失败,key={},value={}", key, cacheValue, e);
            return null;
        }
    }

    /**
     * 获取orderTradeCode
     *
     * @param orderTradeCode
     * @param orderTradeDtlCode
     */
    private String getOrderTradeCode(String orderTradeCode, String orderTradeDtlCode) {
        String msg = "订单支付轮询:orderTradeCode=" + orderTradeCode + ",orderTradeDtlCode=" + orderTradeDtlCode;
        try {
            log.info(msg);
            if (StringUtils.isNotBlank(orderTradeCode)) {
                return orderTradeCode;
            }
            OrderTradeDtlEntity orderTradeDtlEntity = orderTradeDtlMapper.lambdaQuery().select(OrderTradeDtlEntity::getOrderTradeCode).eq(OrderTradeDtlEntity::getCode, orderTradeDtlCode).one();
            return orderTradeDtlEntity.getOrderTradeCode();
        } catch (Exception e) {
            log.error("lockOrderTradeCode error;" + msg, e);
        }
        return "";
    }

    public void processPayNotifyError(String orderTradeDtlCode, String startTime, String exceptionMessage) {

        String errorMessage = (StringUtils.isNotBlank(exceptionMessage) && exceptionMessage.length() > 100) ? exceptionMessage.substring(0, 100) : exceptionMessage;
        String endTime = DateUtil.localDateToString(LocalDateTime.now(), DateUtil.PATTERN_DATETIME);
        String exceptionMessageContent = String.format(CommonConstant.PAY_NOTIFY_EXCEPTION_MESSAGE, startTime,
                endTime, errorMessage);
        //更新保存回调错误信息
        orderTradeDtlMapper.lambdaUpdate().eq(OrderTradeDtlEntity::getCode, orderTradeDtlCode)
                .set(OrderTradeDtlEntity::getNotifyPaidReturn, exceptionMessageContent)
                .set(OrderTradeDtlEntity::getUpdateTime, LocalDateTime.now())
                .update();
        //修改交易单状态异常信息
        OrderTradeDtlEntity orderTradeDtlEntity = orderTradeDtlMapper
                .lambdaQuery().select(OrderTradeDtlEntity::getCode, OrderTradeDtlEntity::getOrderTradeCode)
                .eq(OrderTradeDtlEntity::getCode, orderTradeDtlCode).one();
        orderTradeMapper.lambdaUpdate().eq(OrderTradeEntity::getCode, orderTradeDtlEntity.getOrderTradeCode())
                .set(OrderTradeEntity::getFailStatus, CommonConstant.DICT_ORDER_TRADE_FAIL_STATUS_ABNORMAL)
                .set(OrderTradeEntity::getFailReason, exceptionMessageContent)
                .update();
    }


    @Transactional(rollbackFor = Exception.class)
    public void payNotify(PayNotifyEntity payEntity) {
        PaymentNotifyReq req = new PaymentNotifyReq();
        if (PaymentConstant.TRADE_SERVICE_TYPE_SANDBOX.equals(payEntity.getPayType())) {
            try {
                //睡眠3秒用于事务提交
                Thread.sleep(1000 * 3L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        if (Objects.isNull(payEntity.getLogId())) {
            throw new BizException("paymentLog不存在,支付通道流水号:" + payEntity.getPayNo());
        }

        PaymentLogEntity log1 = paymentLogMapper.lambdaQuery().select(PaymentLogEntity::getServiceType, PaymentLogEntity::getAmount, PaymentLogEntity::getTradeNo,
                        PaymentLogEntity::getUserCode)
                .eq(PaymentLogEntity::getId, payEntity.getLogId()).one();
        req.setOrderTradeDtlCode(log1.getTradeNo());
        req.setPaymentModeType(log1.getServiceType());
        req.setPaymentMchNo(payEntity.getOpenId());
        req.setPayAmount(log1.getAmount());
        req.setTradeTerminal(log1.getServiceType());
        req.setOutTradeNo(payEntity.getPayNo());
        req.setRequestParams(log1.getRequestParams());
        req.setReturnParams(log1.getReturnParams());
        req.setNotifyParams(JSON.toJSONString(payEntity));

        this.paymentNotify(req);

    }

    @Transactional(rollbackFor = Exception.class)
    public boolean paymentNotify(PaymentNotifyReq req) {
        OrderTradeDtlEntity orderTradeDtlEntity = orderTradeDtlMapper.lambdaQuery()
                .eq(OrderTradeDtlEntity::getCode, req.getOrderTradeDtlCode())
                .one();

        // 修改人判断，消息队列消费是获取不到登录人的，那么就取订单支付明细表的创建人
        Long currentUserId = orderTradeDtlEntity.getCreateBy();
        //修改交易明细信息
        orderTradeDtlMapper.lambdaUpdate().eq(OrderTradeDtlEntity::getId, orderTradeDtlEntity.getId())
                .set(OrderTradeDtlEntity::getPaymentModeType, req.getPaymentModeType())
                .set(OrderTradeDtlEntity::getPaymentMchNo, req.getPaymentMchNo())
                .set(OrderTradeDtlEntity::getPayAmount, req.getPayAmount())
//                .set(OrderTradeDtlEntity::getTradeTerminal,req.getTradeTerminal())
                .set(OrderTradeDtlEntity::getOutTradeNo, req.getOutTradeNo())
                .set(OrderTradeDtlEntity::getRequestParams, req.getRequestParams())
                .set(OrderTradeDtlEntity::getReturnParams, req.getReturnParams())
                .set(OrderTradeDtlEntity::getNotifyParams, req.getNotifyParams())
                // 单笔支付明细回调成功只需要改状态，这里不用计算金额
                .set(OrderTradeDtlEntity::getRealTotalAmount, orderTradeDtlEntity.getPaidTotalAmount())
                .set(OrderTradeDtlEntity::getUnpaidTotalAmount, 0)
                .set(OrderTradeDtlEntity::getPayStatus, CommonConstant.DICT_ORDER_TRADE_DTL_SUCCESS)
                .set(OrderTradeDtlEntity::getUpdateBy, currentUserId)
                .set(OrderTradeDtlEntity::getPaySeqNo, DateUtil.localDateTimeToTimestamp(LocalDateTime.now()))
                .set(OrderTradeDtlEntity::getNotifySuccessTime, LocalDateTime.now())
                .set(OrderTradeDtlEntity::getIsHavePaid, CommonConstant.YES)
                .set(OrderTradeDtlEntity::getNotifyPaidReturn, "")
                .update();

        //在线支付刷新订单的状态，主要针对订单线上和线下支付同时存在场景下。受线下支付状态的影响需要变更关联课程订单状态
        orderMapper.lambdaUpdate().eq(OrderEntity::getOrderTradeCode, orderTradeDtlEntity.getOrderTradeCode())
                .eq(OrderEntity::getOrderStatus, CommonConstant.DICT_ORDER_STATUS_TO_PAID)
                .set(OrderEntity::getOrderStatus, CommonConstant.DICT_ORDER_STATUS_PAID_ALL)
                .set(OrderEntity::getUnpaidTotalAmount, 0)
                .set(OrderEntity::getPaidTotalAmount, req.getPayAmount())
                .set(OrderEntity::getUpdateBy, currentUserId)
                .set(OrderEntity::getUpdateTime, LocalDateTime.now())
                .update();

        OrderEntity order = orderMapper.lambdaQuery()
                .eq(OrderEntity::getOrderTradeCode, orderTradeDtlEntity.getOrderTradeCode()).one();
       // OrderDtlEntity orderDtlEntity = orderDtlMapper.lambdaQuery().eq(OrderDtlEntity::getOrderCode, order.getCode()).one();
        //生成权益
        OrderStrategy orderStrategy = orderStrategyContext.buildTradeType(order.getTradeType());
        if(Objects.nonNull(orderStrategy)){
            orderStrategy.processAddRight(orderTradeDtlEntity.getOrderTradeCode());
        }

        //当前流水号支付成功,放至缓存中，用于前台轮询,运行到这里表示业务回调已经执行完成，设置轮询结果为true
        PaymentResultDTO paymentResultDTO = new PaymentResultDTO();
        paymentResultDTO.setRealPayResult(Boolean.TRUE);
        //业务执行结果
        paymentResultDTO.setBizProcessResult(Boolean.TRUE);
        paymentResultDTO.setOptDateTime(LocalDateTime.now());
        paymentResultDTO.setOrderTradeDtlCode(orderTradeDtlEntity.getCode());
        log.info("完成权益执行，设置轮训缓存,数据详情:{}", paymentResultDTO);
        this.savePaymentResult(paymentResultDTO);

        //修改交易单状态
        orderTradeMapper.lambdaUpdate()
                .eq(OrderTradeEntity::getCode, orderTradeDtlEntity.getOrderTradeCode())
                //.eq(OrderTradeEntity::getFailStatus, CommonConstant.DICT_ORDER_TRADE_FAIL_STATUS_ABNORMAL)
                .set(OrderTradeEntity::getFailStatus, CommonConstant.DICT_ORDER_TRADE_FAIL_STATUS_NORMAL)
                .set(OrderTradeEntity::getFailReason, "")
                .set(OrderTradeEntity::getUpdateTime, LocalDateTime.now())
                .set(OrderTradeEntity::getUpdateBy, currentUserId)
                .set(OrderTradeEntity::getLastSuccessTime, LocalDateTime.now())
                .set(OrderTradeEntity::getUnpaidTotalAmount, 0)
                .set(OrderTradeEntity::getPaidTotalAmount, req.getPayAmount())
                .set(OrderTradeEntity::getTradeStatus, CommonConstant.DICT_ORDER_TRADE_STATUS_PAY_FINISH)
                .update();
        return Boolean.TRUE;
    }


    /**
     * 订单支付-新增订单支付明细并且发起支付-C端
     *
     * @param req {@link AddOrderTradeDtlReq}
     * @return {@link PayResp}
     * @author xl
     * @date 2021/1/25 16:39
     */
    @Transactional(rollbackFor = Exception.class)
    public PayResp addOrderTradeDtlAndPay(AddOrderTradeDtlAndPayReq req) {
        OrderTradeEntity orderTradeEntity = orderTradeMapper.lambdaQuery()
                .select(OrderTradeEntity::getCode, OrderTradeEntity::getPayEndTime, OrderTradeEntity::getFailStatus,
                        OrderTradeEntity::getRealTotalAmount,
                        OrderTradeEntity::getPayEndTime)
                .eq(OrderTradeEntity::getCode, req.getOrderTradeCode())
                .one();
        //3秒内不能连续发起支付,目前存在同一交易连续发起支付且都支付了
        boolean payLock = redisCacheService.tryLock(req.getOrderTradeCode(), GlobalConstant.Number.THREE_LONG);
        if (!payLock) {
            throw new BizException("同一交易请勿连续发起支付,3秒后重试");
        }
        String locked = redisCacheService.getKey(String.format(CommonConstant.ORDER_PAY_LOCK_KEY, req.getOrderTradeCode()),
                String.class);
        if (StringUtils.isNotBlank(locked)) {
            //订单被锁住了
            throw new BizException("当前订单已支付，系统正快马加鞭处理中，不能取消或继续支付哦！");
        }
        //订单已支付，不允许继续支付
        if (CommonConstant.DICT_ORDER_TRADE_REAL_PAY_STATUS_PAY_FINISH.equals(orderTradeEntity.getTradeStatus())) {
            throw new BizException("当前订单已支付，系统正快马加鞭处理中，不能取消或继续支付哦！");
        }
        //如果存在异常支付，不允许继续进行支付
        if (CommonConstant.DICT_ORDER_TRADE_FAIL_STATUS_ABNORMAL.equals(orderTradeEntity.getFailStatus())) {
            throw new BizException("订单存在支付成功但权益未生成情况，当前无法继续支付！请稍后在我的订单中再继续支付或联系服务经理处理！");
        }

        LocalDateTime payEndTime = orderTradeEntity.getPayEndTime();
        //查询是否存在已支付的记录
        LambdaQueryWrapper<OrderTradeDtlEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(OrderTradeDtlEntity::getOrderTradeCode, req.getOrderTradeCode())
                .in(OrderTradeDtlEntity::getPayStatus, CommonConstant.DICT_ORDER_TRADE_DTL_SUCCESS)
                .gt(OrderTradeDtlEntity::getPayAmount, 0);

        boolean isHasPaidTradeDtl = orderTradeDtlMapper.exists(lambdaQueryWrapper);

        //未支付订单超过限定的支付时间，不能发起支付
        if (!isHasPaidTradeDtl && Objects.nonNull(payEndTime) && LocalDateTime.now().isAfter(payEndTime)) {
            throw new BizException("当前订单支付已超时，不能发起支付");
        }

        LambdaQueryWrapper<OrderEntity> orderDOLambdaQueryWrapper = new LambdaQueryWrapper<>();
        orderDOLambdaQueryWrapper.eq(OrderEntity::getOrderTradeCode, req.getOrderTradeCode())
                .eq(OrderEntity::getOrderStatus, CommonConstant.DICT_ORDER_STATUS_CANCEL);
        boolean existsInValidOrder = orderMapper.exists(orderDOLambdaQueryWrapper);
        if (existsInValidOrder) {
            throw new BizException("当前订单已经取消，不能发起支付,请刷新页面后再次进入支付");
        }

        if (req.getPaidTotalAmount() <= GlobalConstant.Number.ZERO_INT) {
            return new PayResp();
        }
        PayResp payResp = null;
        //1.新增支付明细
        AddOrderTradeDtlReq addOrderTradeDtlReq = CopierCopyUtils.convertTo(req, AddOrderTradeDtlReq.class);
        //第三方的默认为个人
        addOrderTradeDtlReq.setPayerType(CommonConstant.DICT_PAYMENT_VOUCHER_PAYTYPE_PERSON);
        addOrderTradeDtlReq.setPaymentModeType(req.getPayType());
        OrderEntity orderDO = orderMapper.lambdaQuery()
                .select(OrderEntity::getCode, OrderEntity::getBuyerCustomerUserId,
                        OrderEntity::getBuyerCustomerCode)
                .eq(OrderEntity::getOrderTradeCode, req.getOrderTradeCode())
                .orderByAsc(OrderEntity::getId)
                .one();
        addOrderTradeDtlReq.setPayCustomerUserId(orderDO.getBuyerCustomerUserId());
        addOrderTradeDtlReq.setPayCustomerCode(orderDO.getBuyerCustomerCode());
        //支付名称
        String tradeName = req.getTradeName();
        String productId = "";
        if (StringUtils.isBlank(tradeName)) {
            OrderDtlEntity orderDtlEntity = orderDtlMapper.lambdaQuery().select(OrderDtlEntity::getCode, OrderDtlEntity::getProductName,
                            OrderDtlEntity::getProductId)
                    .eq(OrderDtlEntity::getOrderCode, orderDO.getCode()).one();
            tradeName = StringUtils.isNotBlank(orderDtlEntity.getProductName()) ? orderDtlEntity.getProductName() : "商品支付";
            addOrderTradeDtlReq.setTradeName(tradeName);
            productId = orderDtlEntity.getProductId();
        }
        // 默认支付明细保持一致
        addOrderTradeDtlReq.setRealTotalAmount(addOrderTradeDtlReq.getPaidTotalAmount());
        //线上支付默认不需要审核
        addOrderTradeDtlReq.setIsRequireAudit(CommonConstant.NO);


        String orderTradeDtlCode = this.addOrderTradeDtl(addOrderTradeDtlReq);

        //2.发起支付
        PayReq payReq = CopierCopyUtils.convertTo(req, PayReq.class);
        payReq.setOrderNo(orderTradeDtlCode);
        payReq.setOrderName(tradeName);
        payReq.setOrderAmount(req.getPaidTotalAmount());
        payReq.setOrderTradeCode(req.getOrderTradeCode());
        payReq.setOrderCode(orderDO.getCode());
        //如果存在支付记录则不需要设置最后付款时间，不存在支付记录才设置最后时间
        if (!isHasPaidTradeDtl) {
            payReq.setPayEndTime(orderTradeEntity.getPayEndTime());
        }

        if (!StringUtils.isEmpty(req.getClientIp())) {
            payReq.setClientIp(req.getClientIp().split(",")[0].trim());
        }
        payReq.setProductId(productId);
        PayService payService = payServiceContext.getPayService(payReq.getPayType());
        //测试环境并且支付方式为沙盒支付，订单直接完成
        if (PaymentConstant.TRADE_SERVICE_TYPE_SANDBOX.equals(payReq.getPayType())) {
            if (Objects.nonNull(payService)) {
                JSONObject postBody = new JSONObject();
                postBody.put("orderTradeDtlCode", orderTradeDtlCode);
                postBody.put("payConfigCode", req.getPayConfigCode());
                postBody.put("orderAmount", req.getPaidTotalAmount());
                postBody.put("userCode", req.getUserCode());
                postBody.put("orderName", tradeName);
                payService.notify(postBody.toJSONString(), payReq.getPayType(), new HashMap<>());
                payResp = new PayResp();
                payResp.setResponse(new Response(PaymentConstant.PayResponse.RESULT_CODE_SUCCESS, PaymentConstant.STATUS_PAY_SUCCESS));
                payResp.setOrderTradeDtlCode(orderTradeDtlCode);
            }
        } else {
            if (Objects.nonNull(payService)) {
                payResp = payService.payment(payReq);
                payResp.setOrderTradeDtlCode(orderTradeDtlCode);
                payResp.setPayEndTime(orderTradeEntity.getPayEndTime());
            }
        }
        return payResp;
    }


    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public String addOrderTradeDtl(AddOrderTradeDtlReq req) {
        OrderTradeDtlEntity tradeDtl = CopierCopyUtils.convertTo(req, OrderTradeDtlEntity.class);
        String code = StringUtils.isBlank(req.getCustomTradeDtlCode()) ? CodeGenerator.ORDER_TRADE_DTL_CODE.getCode() :
                req.getCustomTradeDtlCode();
        tradeDtl.setPaymentModeType(req.getPaymentModeType());
        tradeDtl.setCode(code);
        tradeDtl.setPayStatus(req.getPayStatus());


        //默认为未付金额
        tradeDtl.setUnpaidTotalAmount(tradeDtl.getPaidTotalAmount());
        tradeDtl.setPayAmount(tradeDtl.getPaidTotalAmount());

        //如果为空，则默认为待支付
        if (StringUtils.isBlank(req.getPayStatus())) {
            tradeDtl.setPayStatus(CommonConstant.DICT_ORDER_TRADE_DTL_UNPAY);
        }
        tradeDtl.setPaySeqNo(DateUtil.localDateTimeToTimestamp(LocalDateTime.now()));
        tradeDtl.setCreateBy(req.getUserId());

        //如果不为空，则表示已经设置了凭证的时间，为空的情况下考虑可能是钱包支付，所以默认为钱包支付传过来的支付时间
        if (Objects.isNull(tradeDtl.getNotifySuccessTime())) {
            tradeDtl.setNotifySuccessTime(req.getNotifySuccessTime());
        }
        //如果为空，默认设置为否
        if (StringUtils.isBlank(tradeDtl.getIsHavePaid())) {
            tradeDtl.setIsHavePaid(CommonConstant.NO);
        }
        orderTradeDtlMapper.insert(tradeDtl);
        return tradeDtl.getCode();
    }
}
