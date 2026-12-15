package com.yoao.boot.pay.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.entity.PaymentConfigEntity;
import com.yoao.boot.pay.entity.PaymentLogEntity;
import com.yoao.boot.pay.request.*;
import com.yoao.boot.pay.service.PayService;
import com.yoao.boot.pay.service.PaymentConfigService;
import com.yoao.boot.pay.service.PaymentLogService;
import com.yoao.boot.pay.service.session.SessionTokenService;
import com.yoao.boot.pay.utils.WechatVirtualPayApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 微信小程序虚拟支付服务类(米大师xpay,道具直购/代币充值)
 * </p>
 * <p>
 * 接入说明:<br>
 * 1.小程序后台开通虚拟支付,基本配置获取offerId/现网AppKey/沙箱AppKey;<br>
 * 2.t_payment_config 新增配置,payment_mode_type=TRADE_SERVICE_TYPE_WXPAY_VIRTUAL,
 * app_key存现网AppKey,extend_params存{"offerId":"...","sandboxAppKey":"...","env":0,"mode":"short_series_goods"};<br>
 * 3.发起支付无服务端下单API,由本服务组装signData+双签名返回前端,前端调
 * wx.requestVirtualPayment拉起支付;<br>
 * 4.支付结果以微信推送的xpay_goods_deliver_notify回调+主动查单双通道为准,
 * 同一outTradeNo回调会重试,发货逻辑必须幂等;<br>
 * 5.退款为异步任务,通过/xpay/refund_order启动,最终结果由query_order或退款回调确认,
 * 仅安卓现金单支持商户侧退款,iOS退款走苹果渠道。
 * </p>
 *
 * @author oy
 * @since 2026/8/31
 */
@Slf4j
@Service("wechatVirtualPayService")
public class WechatVirtualPayServiceImpl extends AbstractPayServiceImpl implements PayService {

    @Autowired
    private PaymentLogService paymentLogService;
    @Autowired
    private PaymentConfigService paymentConfigService;
    @Autowired
    private RedisCacheService redisCacheService;
    @Autowired
    private SessionTokenService sessionTokenService;

    @Override
    public boolean supports(String payType) {
        return (PaymentConstant.TRADE_SERVICE_TYPE_WXPAY_VIRTUAL.equals(payType));
    }

    /**
     * 组装虚拟支付参数返回前端拉起支付
     * <p>前端拿到returnParams中的mode/signData/paySig/signature四要素后调
     * wx.requestVirtualPayment,注意前端success回调只算弱确认,到账以后端回调为准</p>
     */
    @Override
    protected PaymentResponseEntity processPayment(PaymentRequestEntity paymentRequestEntity) throws Exception {
        PaymentConfigEntity paymentConfigEntity = paymentRequestEntity.getPaymentConfigEntity();
        PayReq payReq = paymentRequestEntity.getPayReq();
        log.debug("微信虚拟支付请求:{}", payReq.getOrderNo());

        //签名依赖用户最新session_key,优先取缓存,不存在则用wx.login的code换取
        String sessionKey = this.getSessionKey(payReq);
        if (StringUtils.isBlank(sessionKey)) {
            log.error("虚拟支付获取session_key失败,orderNo:{}", payReq.getOrderNo());
            throw new BizException("获取session_key失败,请重新登录后支付");
        }
        WechatVirtualPayApi virtualPayApi = new WechatVirtualPayApi(paymentConfigEntity);
        return virtualPayApi.buildPayParams(payReq.getOrderNo(), payReq.getOrderAmount(), payReq.getOpenId(),
                sessionKey, payReq.getProductId(), payReq.getAttach());
    }

    /**
     * 处理虚拟支付发货通知(xpay_goods_deliver_notify)
     * <p>微信消息推送POST的JSON报文,发货通知不携带验签凭证,
     * 参照视频号支付方式主动调query_order查单确认真实性,同时校验金额</p>
     */
    @Override
    protected PayNotifyEntity processNotify(PayNotifyEntity payNotifyEntity, String postBody, String payType, Map<String, String> heads) {
        //1.解析通知内容
        PayVirtualNotifyData notifyData = JSON.parseObject(postBody, PayVirtualNotifyData.class);
        if (null == notifyData || !PaymentConstant.VP_EVENT_GOODS_DELIVER_NOTIFY.equals(notifyData.getEvent())) {
            return payNotifyEntity;
        }
        String outTradeNo = notifyData.getOutTradeNo();
        //2.校验支付日志
        PaymentLogEntity paymentLogDO = paymentLogService.getPaymentLog(payType, outTradeNo, PaymentConstant.TRADE_TYPE_PAY);
        if (Objects.isNull(paymentLogDO)) {
            log.warn("virtual paymentLogDO is null, orderNo = {}", outTradeNo);
            return payNotifyEntity;
        }
        //设置返回状态
        payNotifyEntity.setLogId(paymentLogDO.getId());
        payNotifyEntity.setLogStatus(paymentLogDO.getStatus());
        payNotifyEntity.setMqStatus(paymentLogDO.getMqStatus());
        //如果已经产生支付时间,表示已进行过异步消息处理,同一单号微信会重复推送,直接返回保证幂等
        if (Objects.nonNull(paymentLogDO.getTradePayTime())) {
            return payNotifyEntity;
        }
        PaymentConfigEntity paymentConfigEntity = paymentConfigService.getPaymentConfigById(paymentLogDO.getPaymentId());
        //3.查单验证
        boolean result = false;
        try {
            String token = sessionTokenService.getWechatMiniAccessToken();
            if (StringUtils.isBlank(token)) {
                log.error("虚拟支付回调验证获取token失败,orderNo:{}", outTradeNo);
                return payNotifyEntity;
            }
            WechatVirtualPayApi virtualPayApi = new WechatVirtualPayApi(paymentConfigEntity);
            JSONObject queryResult = virtualPayApi.queryOrder(token, notifyData.getOpenId(), outTradeNo);
            payNotifyEntity.setVerifiedResponseParams(Objects.nonNull(queryResult) ? queryResult.toJSONString() : "");
            if (Objects.nonNull(queryResult)
                    && queryResult.getIntValue("errcode") == 0
                    && Objects.nonNull(queryResult.get("order"))) {
                result = true;
            } else {
                log.error("虚拟支付查单验证失败,orderNo:{},queryResult:{}", outTradeNo, queryResult);
            }
        } catch (Exception e) {
            log.error("虚拟支付查单验证异常,orderNo:{}", outTradeNo, e);
        }
        //4.更新日志
        if (result) {
            payNotifyEntity.setTradeNo(paymentLogDO.getTradeNo());
            Integer payAmount = Objects.nonNull(notifyData.getGoodsInfo()) ? notifyData.getGoodsInfo().getActualPrice() : null;
            log.debug("虚拟支付交易单号:{},回调通知订单金额:{},日志金额:{}",
                    paymentLogDO.getTradeNo(), payAmount, paymentLogDO.getAmount());
            if (Objects.nonNull(payAmount) && payAmount.equals(paymentLogDO.getAmount())) {
                if (Objects.nonNull(notifyData.getWeChatPayInfo())) {
                    payNotifyEntity.setPayNo(notifyData.getWeChatPayInfo().getTransactionId());
                    //支付时间为秒级时间戳
                    Long paidTime = notifyData.getWeChatPayInfo().getPaidTime();
                    if (Objects.nonNull(paidTime)) {
                        payNotifyEntity.setPayTime(new Date(paidTime * 1000));
                    }
                }
                payNotifyEntity.setAppId(paymentConfigEntity.getAppId());
                payNotifyEntity.setOpenId(notifyData.getOpenId());
                payNotifyEntity.getResponse().setResultMsg(PaymentConstant.STATUS_PAY_SUCCESS);
                payNotifyEntity.getResponse().setResultCode(PaymentConstant.PayResponse.RESULT_CODE_SUCCESS);
                payNotifyEntity.setNotifyResult(PaymentConstant.STATUS_PAY_SUCCESS);
            } else {
                log.error("虚拟支付回调金额不一致,orderNo:{},回调金额:{},日志金额:{}",
                        outTradeNo, payAmount, paymentLogDO.getAmount());
            }
        } else {
            payNotifyEntity.getResponse().setResultMsg("virtual pay query order verify failed");
        }
        return payNotifyEntity;
    }


    /**
     * 获取session_key:优先取redis缓存(code2session时已存),缓存失效则用wx.login的code换取
     */
    private String getSessionKey(PayReq payReq) {
        //1.取redis缓存
        String sessionKey = redisCacheService.get("mobile-customer-wechat-session-key", payReq.getOpenId(), String.class);
        if (StringUtils.isNotBlank(sessionKey)) {
            return sessionKey;
        }
        //2.用code换取最新session_key
        if (StringUtils.isNotBlank(payReq.getWxCode())) {
            return sessionTokenService.getSessionKey(payReq.getWxCode());
        }
        return null;
    }



}
