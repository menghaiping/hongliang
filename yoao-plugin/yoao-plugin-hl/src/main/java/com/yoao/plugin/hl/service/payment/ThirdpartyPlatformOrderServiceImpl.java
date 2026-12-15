package com.yoao.plugin.hl.service.payment;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.common.CodeListCanNullRequest;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.mongo.MongoAuditService;
import com.yoao.boot.mongo.ThirdPartyCallBackLogDocument;
import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.entity.PaymentConfigEntity;
import com.yoao.boot.pay.entity.PaymentLogEntity;
import com.yoao.boot.pay.service.impl.WechatVirtualPayServiceImpl;
import com.yoao.boot.pay.service.session.SessionTokenService;
import com.yoao.boot.pay.utils.WechatVirtualPayApi;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.entity.order.OrderEntity;
import com.yoao.plugin.hl.entity.payment.ThirdpartyPlatformConfigEntity;
import com.yoao.plugin.hl.mapper.order.OrderMapper;
import com.yoao.plugin.hl.mapper.payment.PaymentConfigMapper;
import com.yoao.plugin.hl.mapper.payment.ThirdpartyPlatformConfigMapper;
import com.yoao.plugin.hl.service.payment.event.ThirdPartyEventStrategyContext;
import com.yoao.plugin.hl.service.payment.event.ThirdpartyEventStrategy;
import com.yoao.plugin.hl.service.payment.util.AesException;
import com.yoao.plugin.hl.service.payment.util.WXBizMsgCrypt;
import com.yoao.plugin.hl.vo.payment.GetVirtualPayOrderPushDTO;
import com.yoao.plugin.hl.vo.payment.VirtualOrderDeliveryResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;


/**
 * @Author chengchao
 * @Date 8:55 2023/3/6
 **/
@Slf4j
@Service
public class ThirdpartyPlatformOrderServiceImpl {


    @Autowired
    private ThirdpartyPlatformConfigMapper thirdpartyPlatformConfigManager;
    @Autowired
    private ThirdPartyEventStrategyContext thirdPartyEventStrategyContext;
    @Autowired
    private PaymentLogServiceImpl paymentLogService;
    @Autowired
    private PaymentConfigMapper paymentConfigMapper;
    @Autowired
    private SessionTokenService sessionTokenService;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private RedisCacheService redisCacheService;
    @Autowired
    private WechatVirtualPayServiceImpl wechatVirtualPayService;
    @Autowired
    private MongoAuditService mongoAuditService;


    /**
     * 视频号订单支付成功回调
     *
     * @return {@link String}
     * @Author chengchao
     * @Date 17:12 2023/3/4
     * @Param [req]
     **/
    @Transactional(rollbackFor = Exception.class)
    public String orderPaySuccessCallBack(HttpServletRequest request) throws IOException, AesException {
        String signature = request.getParameter("signature");
        String timestamp = request.getParameter("timestamp");
        String nonce = request.getParameter("nonce");
        String openid = request.getParameter("openid");
        String encType = request.getParameter("encrypt_type");
        String msgSignature = request.getParameter("msg_signature");
        String requestBody = "";
        ThirdPartyCallBackLogDocument thirdPartyCallBackLogDocument = new ThirdPartyCallBackLogDocument();
        thirdPartyCallBackLogDocument.setSignature(signature);
        thirdPartyCallBackLogDocument.setTimestamp(timestamp);
        thirdPartyCallBackLogDocument.setNonce(nonce);
        thirdPartyCallBackLogDocument.setOpenid(openid);
        thirdPartyCallBackLogDocument.setEncType(encType);
        thirdPartyCallBackLogDocument.setMsgSignature(msgSignature);
        thirdPartyCallBackLogDocument.setRequestMethod(request.getMethod());
        thirdPartyCallBackLogDocument.setIsDelete(GlobalConstant.Number.ZERO_INT);
        thirdPartyCallBackLogDocument.setCreateBy(GlobalConstant.Number.ONE_LONG);
        thirdPartyCallBackLogDocument.setGmtCreate(LocalDateTime.now());
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            requestBody = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
            thirdPartyCallBackLogDocument.setRequestBody(requestBody);
        } else if ("GET".equalsIgnoreCase(request.getMethod())) {
            thirdPartyCallBackLogDocument.setEchostr(request.getParameter("echostr"));
            mongoAuditService.saveThirdPartyCallBackLog(thirdPartyCallBackLogDocument);
            return request.getParameter("echostr");
        }
        log.info("第三方回调请求参数：{},{}", JSON.toJSONString(request.getParameterMap()), requestBody);
        AtomicReference<String> callBackResult = new AtomicReference<>("fail");
        if (StringUtils.isBlank(requestBody)) {
            return callBackResult.get();
        }
        JSONObject callbackObject = JSON.parseObject(requestBody);
        //第三方小店名称
        String toUserName = callbackObject.getString("ToUserName");
        //获取第方小店配置appid和appsecret
        ThirdpartyPlatformConfigEntity thirdpartyPlatformConfig = thirdpartyPlatformConfigManager.lambdaQuery().select(
                        ThirdpartyPlatformConfigEntity::getCode,
                        ThirdpartyPlatformConfigEntity::getAppId,
                        ThirdpartyPlatformConfigEntity::getAppSecret,
                        ThirdpartyPlatformConfigEntity::getToken,
                        ThirdpartyPlatformConfigEntity::getEncodingAesKey)
                .eq(ThirdpartyPlatformConfigEntity::getName, toUserName).one();
        if (Objects.isNull(thirdpartyPlatformConfig)) {
            // mongoTemplate.insert(thirdPartyCallBackLogDO);
            return callBackResult.get();
        }
        JSONObject encryptObject = getCallbackResult(thirdpartyPlatformConfig.getToken(), thirdpartyPlatformConfig.getEncodingAesKey(), thirdpartyPlatformConfig.getAppId(), msgSignature, timestamp, nonce, requestBody);
        thirdPartyCallBackLogDocument.setEncryptBody(JSON.toJSONString(encryptObject));
        mongoAuditService.saveThirdPartyCallBackLog(thirdPartyCallBackLogDocument);
        if (Objects.isNull(encryptObject)) {
            return callBackResult.get();
        }
        //只处理特定的几个事件
        String event = encryptObject.getString("Event");
        ThirdpartyEventStrategy thirdpartyEventStrategy = thirdPartyEventStrategyContext.buildEvent(event);
        if (Objects.isNull(thirdpartyEventStrategy)) {
            return "success";
        }
        callBackResult = thirdpartyEventStrategy.dealCallBack(encryptObject, callBackResult, event,
                thirdpartyPlatformConfig, toUserName);
        return callBackResult.get();
    }


    private JSONObject getCallbackResult(String token, String encodingAesKey, String appId, String msgSignature, String timeStamp, String nonce, String postData) throws AesException {
        WXBizMsgCrypt wxBizMsgCrypt = new WXBizMsgCrypt(token, encodingAesKey, appId);
        String result = wxBizMsgCrypt.decryptMsg(msgSignature, timeStamp, nonce, postData);
        log.info("解密获得的订单信息：{}", result);
        if (StringUtils.isNotBlank(result)) {
            return JSONObject.parseObject(result);
        } else {
            return null;
        }
    }


    @Transactional(rollbackFor = Exception.class)
    public Boolean pushVirtualPayDeliverInfo(CodeListCanNullRequest req) {
        List<GetVirtualPayOrderPushDTO> virtualPayOrderList = orderMapper.getAllVirtualPayOrderPushInfo(req.getCodes());
        if (CollectionUtils.isEmpty(virtualPayOrderList)) {
            log.info("pushVirtualPayDeliverInfo 无待补发的虚拟支付订单");
            return Boolean.TRUE;
        }
        log.info("pushVirtualPayDeliverInfo 待处理虚拟支付订单数:{}", virtualPayOrderList.size());
        ExecutorService executor = Executors.newFixedThreadPool(GlobalConstant.Number.TEN_INT);
        long expireTime = virtualPayOrderList.size() * 2L;
        for (GetVirtualPayOrderPushDTO pushInfo : virtualPayOrderList) {
            String outTradeNo = pushInfo.getOutTradeNo();
            if (StringUtils.isBlank(outTradeNo)) {
                log.warn("pushVirtualPayDeliverInfo 跳过 outTradeNo 为空的订单:{}", JSONObject.toJSONString(pushInfo));
                continue;
            }
            Boolean lock = redisCacheService.tryLock(outTradeNo, expireTime);
            log.info("pushVirtualPayDeliverInfo 加锁 key:{}; lock:{}; orderCode:{}", outTradeNo, lock, pushInfo.getCode());
            if (!lock) {
                continue;
            }
            Callable<Boolean> task = () ->
                    this.handleVirtualPayDeliverInfo(pushInfo);
            executor.submit(task);
        }
        executor.shutdown();
        return Boolean.TRUE;
    }

    private Boolean handleVirtualPayDeliverInfo(GetVirtualPayOrderPushDTO pushInfo) {
        String orderCode = pushInfo.getCode();
        String outTradeNo = pushInfo.getOutTradeNo();
        try {
            //1.查单确认发货状态
            VirtualOrderDeliveryResult queryResult = this.queryVirtualPayDeliveryStatus(pushInfo.getOutTradeNo(),
                    pushInfo.getOrderTradeDtlCode());
            log.info("handleVirtualPayDeliverInfo 查单 orderCode:{}, outTradeNo:{}, success:{}, delivered:{}, orderStatus:{}",
                    orderCode, outTradeNo, queryResult.getSuccess(), queryResult.getDelivered(), queryResult.getOrderStatus());
            if (Boolean.FALSE.equals(queryResult.getSuccess())) {
                log.error("handleVirtualPayDeliverInfo 查单失败 orderCode:{}, outTradeNo:{}, errMsg:{}",
                        orderCode, outTradeNo, queryResult.getErrorMsg());
                return Boolean.FALSE;
            }
            boolean delivered = Boolean.TRUE.equals(queryResult.getDelivered());
            //2.未发货先调notify_provide_goods
            if (!delivered) {
                boolean notifyOk = this.notifyVirtualPayProvideGoods(outTradeNo);
                log.info("handleVirtualPayDeliverInfo notify_provide_goods orderCode:{}, outTradeNo:{}, result:{}",
                        orderCode, outTradeNo, notifyOk);
                if (!notifyOk) {
                    //通知失败,保持未推送状态,等待下一轮重试
                    orderMapper.lambdaUpdate()
                            .set(OrderEntity::getWechatPushStatus, CommonConstant.NO)
                            .set(OrderEntity::getWechatPushFailDesc, "notify_provide_goods调用失败")
                            .set(OrderEntity::getUpdateTime, LocalDateTime.now())
                            .eq(OrderEntity::getCode, orderCode)
                            .update();
                    return Boolean.FALSE;
                }
                //3.通知成功后再查单确认状态,避免误判
                VirtualOrderDeliveryResult recheck = this.queryVirtualPayDeliveryStatus(outTradeNo,
                        pushInfo.getOrderTradeDtlCode());
                if (Boolean.FALSE.equals(recheck.getSuccess()) || Boolean.FALSE.equals(recheck.getDelivered())) {
                    log.error("handleVirtualPayDeliverInfo notify后查单仍未发货 orderCode:{}, outTradeNo:{}, recheck:{}",
                            orderCode, outTradeNo, JSONObject.toJSONString(recheck));
                    orderMapper.lambdaUpdate()
                            .set(OrderEntity::getWechatPushStatus, CommonConstant.NO)
                            .set(OrderEntity::getWechatPushFailDesc, "notify后查单仍未发货,status=" + recheck.getOrderStatus())
                            .set(OrderEntity::getUpdateTime, LocalDateTime.now())
                            .eq(OrderEntity::getCode, orderCode)
                            .update();
                    return Boolean.FALSE;
                }
            }
            //4.更新wechat_push_status=已推送
            orderMapper.lambdaUpdate()
                    .set(OrderEntity::getWechatPushStatus, CommonConstant.YES)
                    .set(OrderEntity::getWechatPushFailDesc, "")
                    .set(OrderEntity::getUpdateTime, LocalDateTime.now())
                    .eq(OrderEntity::getCode, orderCode)
                    .update();
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("handleVirtualPayDeliverInfo 异常 orderCode:{}, outTradeNo:{}", orderCode, outTradeNo, e);
            orderMapper.lambdaUpdate()
                    .set(OrderEntity::getWechatPushStatus, CommonConstant.NO)
                    .set(OrderEntity::getWechatPushFailDesc, "处理异常:" + e.getMessage())
                    .set(OrderEntity::getUpdateTime, LocalDateTime.now())
                    .eq(OrderEntity::getCode, orderCode)
                    .update();
            return Boolean.FALSE;
        }
    }


    /**
     * 查询微信虚拟支付(米大师xpay)订单的发货状态
     * <p>调用pay_v2.queryOrder接口,通过order.status判断:
     * 2=已支付待发货,3=发货中,4=已发货;正常情况下微信会主动推送xpay_goods_deliver_notify,
     * 此接口用于推送丢失或补偿场景下主动查单确认</p>
     *
     * @param orderNo 业务订单号(outTradeNo)
     * @return {@link VirtualOrderDeliveryResult} 包含订单状态、是否已发货
     */
    public VirtualOrderDeliveryResult queryVirtualPayDeliveryStatus(String orderNo,
                                                                    String orderTradeDtlCode) {
        if (StringUtils.isBlank(orderNo)) {
            log.error("查询虚拟支付发货状态失败,订单号为空");
            return VirtualOrderDeliveryResult.fail("订单号不能为空");
        }
        PaymentLogEntity paymentLogDO = paymentLogService.getPaymentLog(
                PaymentConstant.TRADE_SERVICE_TYPE_WXPAY_VIRTUAL, orderTradeDtlCode, PaymentConstant.TRADE_TYPE_PAY
        );
        if (Objects.isNull(paymentLogDO)) {
            log.error("查询虚拟支付发货状态失败,未找到支付日志,orderNo:{}", orderNo);
            return VirtualOrderDeliveryResult.fail("未找到虚拟支付日志,orderNo=" + orderNo);
        }
        if (StringUtils.isBlank(paymentLogDO.getReturnParams())) {
            return VirtualOrderDeliveryResult.fail("支付记录中无openid,无法查询");
        }
        String openId = JSONObject.parseObject(paymentLogDO.getReturnParams()).getString("openid");
        if (StringUtils.isBlank(openId)) {
            return VirtualOrderDeliveryResult.fail("支付记录中无openid,无法查询");
        }
        PaymentConfigEntity paymentConfigDO = paymentConfigMapper.selectById(paymentLogDO.getPaymentId());
        if (Objects.isNull(paymentConfigDO)) {
            return VirtualOrderDeliveryResult.fail("支付配置不存在,paymentId=" + paymentLogDO.getPaymentId());
        }
        String token = sessionTokenService.getWechatMiniAccessToken();
        if (StringUtils.isBlank(token)) {
            return VirtualOrderDeliveryResult.fail("获取access_token失败,appId=" + paymentConfigDO.getAppId());
        }
        WechatVirtualPayApi virtualPayApi = new WechatVirtualPayApi(paymentConfigDO);
        JSONObject queryResult = virtualPayApi.queryOrder(token, openId, orderTradeDtlCode);
        log.info("查询虚拟支付发货状态,orderNo:{},queryResult:{}", orderTradeDtlCode, queryResult);
        if (Objects.isNull(queryResult) || queryResult.getIntValue("errcode") != 0) {
            String errMsg = Objects.nonNull(queryResult) ? queryResult.getString("errmsg") : "查单接口无响应";
            return VirtualOrderDeliveryResult.fail("query_order失败:" + errMsg);
        }
        JSONObject order = queryResult.getJSONObject("order");
        if (Objects.isNull(order)) {
            return VirtualOrderDeliveryResult.fail("query_order返回结果无order字段");
        }
        Integer status = order.getInteger("status");
        VirtualOrderDeliveryResult result = new VirtualOrderDeliveryResult();
        result.setSuccess(true);
        result.setOrderNo(orderNo);
        result.setOpenId(openId);
        result.setOrderStatus(status);
        result.setDelivered(!PaymentConstant.VP_ORDER_STATUS_NOT_DELIVERED.equals(status));
        result.setWxOrderId(order.getString("wx_order_id"));
        result.setTransactionId(order.getString("wxpay_order_id"));
        result.setProvideTime(order.getLong("provide_time"));
        return result;
    }

    /**
     * 通知微信虚拟支付(米大师xpay)订单已发货完成
     * <p>正常情况下通过xpay_goods_deliver_notify推送确认发货,此接口仅用于推送丢失/重试场景。
     * 调用后需重新查单确认order.status=4</p>
     *
     * @param orderNo 业务订单号(outTradeNo)
     * @return 是否通知成功
     */
    public boolean notifyVirtualPayProvideGoods(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            log.error("通知虚拟支付发货失败,订单号为空");
            return false;
        }
        PaymentLogEntity paymentLogDO = paymentLogService.getPaymentLog(
                PaymentConstant.TRADE_SERVICE_TYPE_WXPAY_VIRTUAL, orderNo, PaymentConstant.TRADE_TYPE_PAY);
        if (Objects.isNull(paymentLogDO)) {
            log.error("通知虚拟支付发货失败,未找到支付日志,orderNo:{}", orderNo);
            return false;
        }
        if (StringUtils.isBlank(paymentLogDO.getReturnParams())) {
            log.error("通知虚拟支付发货失败,支付记录无openid,orderNo:{}", orderNo);
            return false;
        }
        String openId = JSONObject.parseObject(paymentLogDO.getReturnParams()).getString("openid");
        if (StringUtils.isBlank(openId)) {
            log.error("通知虚拟支付发货失败,支付记录无openid,orderNo:{}", orderNo);
            return false;
        }
        PaymentConfigEntity paymentConfigDO = paymentConfigMapper.getByCode(paymentLogDO.getPaymentConfigCode());
        if (Objects.isNull(paymentConfigDO)) {
            log.error("通知虚拟支付发货失败,支付配置不存在,paymentId:{}", paymentLogDO.getPaymentConfigCode());
            return false;
        }
        String token = sessionTokenService.getWechatMiniAccessToken();
        if (StringUtils.isBlank(token)) {
            log.error("通知虚拟支付发货失败,获取access_token失败,appId:{}", paymentConfigDO.getAppId());
            return false;
        }
        WechatVirtualPayApi virtualPayApi = new WechatVirtualPayApi(paymentConfigDO);
        JSONObject notifyResult = virtualPayApi.notifyProvideGoods(token, orderNo, null);
        log.info("通知虚拟支付发货结果,orderNo:{},notifyResult:{}", orderNo, notifyResult);
        return Objects.nonNull(notifyResult) && notifyResult.getIntValue("errcode") == 0;
    }
}
