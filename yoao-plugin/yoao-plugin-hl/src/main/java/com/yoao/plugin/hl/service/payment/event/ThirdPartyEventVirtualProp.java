package com.yoao.plugin.hl.service.payment.event;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.entity.PaymentNotifyLogEntity;
import com.yoao.boot.pay.request.PayNotifyEntity;
import com.yoao.boot.pay.service.PayService;
import com.yoao.boot.pay.service.impl.PayServiceContext;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.entity.payment.ThirdpartyPlatformConfigEntity;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.service.payment.PaymentLogServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.xmlbeans.impl.common.SystemCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 视频号订单处理策略
 *
 * @Author chengchao
 * @Date 10:00 2023/3/6
 **/
@Slf4j
@Component
public class ThirdPartyEventVirtualProp implements ThirdpartyEventStrategy {

    @Autowired
    @Lazy
    private PayServiceContext payServiceContext;

    @Autowired
    private PaymentLogServiceImpl paymentLogService;
    @Autowired
    private SystemCacheService systemCacheService;


    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    @Override
    public AtomicReference<String> dealCallBack(JSONObject encryptObject,
                                                AtomicReference<String> callBackResult,
                                                String event,
                                                ThirdpartyPlatformConfigEntity thirdpartyPlatformConfig,
                                                String toUserName) {
        if ("xpay_refund_notify".equals(event)) {
            callBackResult.set(JSON.toJSONString(successResp()));
            return callBackResult;
        }
        PayNotifyEntity notify = null;
        PaymentNotifyLogEntity paymentNotifyLogDO = new PaymentNotifyLogEntity();
        paymentNotifyLogDO.setPayType(PaymentConstant.TRADE_SERVICE_TYPE_WXPAY_VIRTUAL);
        paymentNotifyLogDO.setPostBody(JSONObject.toJSONString(encryptObject));
        paymentNotifyLogDO.setHeads("");
        paymentNotifyLogDO.setNotifyTime(LocalDateTime.now());
        try {
            PayService payService = payServiceContext.getPayService(PaymentConstant.TRADE_SERVICE_TYPE_WXPAY_VIRTUAL);
            if (Objects.nonNull(payService)) {
                notify = payService.notify(JSONObject.toJSONString(encryptObject), PaymentConstant.TRADE_SERVICE_TYPE_WXPAY_VIRTUAL, Collections.emptyMap());
                log.info("微信虚拟支付回调处理结果:{}", JSON.toJSONString(notify));
                //返回日志
                paymentNotifyLogDO.setTradeCode(notify.getTradeNo());
                paymentNotifyLogDO.setOutTradeCode(notify.getPayNo());
                paymentNotifyLogDO.setNotifyResult(JSONObject.toJSONString(notify));
                if (PaymentConstant.STATUS_PAY_SUCCESS.equals(notify.getNotifyResult())) {
                    callBackResult.set(JSON.toJSONString(successResp()));
                } else {
                    callBackResult.set(JSON.toJSONString(errorResp("处理异常！")));
                }
                return callBackResult;
            } else {
                callBackResult.set(JSON.toJSONString(errorResp("处理异常！")));
            }
        } catch (Exception e) {
            paymentNotifyLogDO.setErrorMsg(e.getMessage());
            log.error("回调失败,错误原因:{}", e.getMessage());
            callBackResult.set(JSON.toJSONString(errorResp(e.getMessage())));
        } finally {
            //保存回调日志
            paymentLogService.addNotifyLog(paymentNotifyLogDO);

        }
        return callBackResult;
    }

    @Override
    public Boolean isMatchEvent(String event) {
        String eventStr = systemCacheService.getDictValueByCode(CommonConstant.DICT_VIRTUAL_PAYMENT_CALLBACK_EVENT);
        if (StringUtils.isBlank(eventStr)) {
            return Boolean.FALSE;
        }
        return Arrays.asList(eventStr.split(",")).contains(event);
    }

    private Map<String, Object> successResp() {
        Map<String, Object> resp = new HashMap<>();
        resp.put("ErrCode", 0);
        resp.put("ErrMsg", "success");
        return resp;
    }

    private Map<String, Object> errorResp(String errMsg) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("ErrCode", -1);
        resp.put("ErrMsg", errMsg);
        return resp;
    }
}