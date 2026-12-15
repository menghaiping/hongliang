package com.yoao.boot.pay.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.entity.PaymentConfigEntity;
import com.yoao.boot.pay.entity.PaymentLogEntity;
import com.yoao.boot.pay.request.PayNotifyEntity;
import com.yoao.boot.pay.request.PaymentRequestEntity;
import com.yoao.boot.pay.request.PaymentResponseEntity;
import com.yoao.boot.pay.service.PayService;
import com.yoao.boot.pay.service.PaymentConfigService;
import com.yoao.boot.pay.service.PaymentLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

/**
 * 沙盒支付
 */
@Slf4j
@Service("sandboxPayService")
public class SandboxPayServiceImpl extends AbstractPayServiceImpl implements PayService {
    @Autowired
    private PaymentLogService paymentLogService;
    @Autowired
    private PaymentConfigService paymentConfigService;

    @Override
    public boolean supports(String payType) {
        return (PaymentConstant.TRADE_SERVICE_TYPE_SANDBOX.equals(payType));
    }

    /**
     * configCode:1302012311531378888875499 默认
     *
     * @param paymentRequestEntity
     * @return
     * @throws Exception
     */
    @Override
    protected PaymentResponseEntity processPayment(PaymentRequestEntity paymentRequestEntity) throws Exception {
        return new PaymentResponseEntity();
    }

    /**
     * @param payNotifyEntity
     * @param postBody        需要定义
     * @param payType
     * @param heads
     * @return
     */
    @Override
    public PayNotifyEntity processNotify(PayNotifyEntity payNotifyEntity, String postBody, String payType, Map<String, String> heads) {
        JSONObject notifyJsonObject = JSONObject.parseObject(postBody);
        //交易单号
        String orderNo = notifyJsonObject.getString("orderTradeDtlCode");
        String payConfigCode = notifyJsonObject.getString("payConfigCode");
        Integer orderAmount = notifyJsonObject.getInteger("orderAmount");
        String userCode = notifyJsonObject.getString("userCode");
        String orderName = notifyJsonObject.getString("orderName");
        try {
            PaymentConfigEntity paymentConfigEntity = paymentConfigService.getPaymentConfig(payConfigCode);
            PaymentLogEntity paymentLogEntity = new PaymentLogEntity();
            paymentLogEntity.setCode(CodeGenerator.PAYMENT_LOG.getCode());
            paymentLogEntity.setCcy(paymentConfigEntity.getCcy());
            paymentLogEntity.setReturnParams(postBody);
            paymentLogEntity.setRequestParams("");
            paymentLogEntity.setResponseParams("");
            paymentLogEntity.setResultCode(PaymentConstant.STATUS_PAY_SUCCESS);
            paymentLogEntity.setResultMsg("");
            //支付还是退款
            paymentLogEntity.setTradeType(PaymentConstant.TRADE_TYPE_PAY);
            paymentLogEntity.setPaymentConfigCode(payConfigCode);
            paymentLogEntity.setUserCode(userCode);
            paymentLogEntity.setTradeNo(orderNo);
            paymentLogEntity.setAmount(orderAmount);
            paymentLogEntity.setTradeName(orderName);
            paymentLogEntity.setServiceName(paymentConfigEntity.getName());
            paymentLogEntity.setServiceType(paymentConfigEntity.getPaymentModeType());
            paymentLogEntity.setPaymentId(paymentConfigEntity.getId());
            paymentLogEntity.setTradeBeginTime(LocalDateTime.now());
            paymentLogEntity.setTradeType(PaymentConstant.TRADE_TYPE_PAY);
            paymentLogEntity.setStatus(PaymentConstant.LOG_STATUS_INIT);
            paymentLogService.saveOrUpdatePaymentLog(paymentLogEntity);

            //成功的情况下返回这个
            payNotifyEntity.setLogId(paymentLogEntity.getId());
            payNotifyEntity.setLogStatus(PaymentConstant.LOG_STATUS_INIT);
            payNotifyEntity.setTradeNo(orderNo);
            payNotifyEntity.getResponse().setResultMsg(PaymentConstant.STATUS_PAY_SUCCESS);
            payNotifyEntity.getResponse().setResultCode(PaymentConstant.PayResponse.RESULT_CODE_SUCCESS);
            payNotifyEntity.setNotifyResult(PaymentConstant.STATUS_PAY_SUCCESS);
            payNotifyEntity.setPayTime(new Date());
            payNotifyEntity.setPayType(payType);
        } catch (Exception e) {
            payNotifyEntity.getResponse().setResultMsg(PaymentConstant.STATUS_PAY_FAIL);
            payNotifyEntity.getResponse().setResultCode(PaymentConstant.PayResponse.RESULT_CODE_FAIL);
            payNotifyEntity.setNotifyResult(PaymentConstant.STATUS_PAY_FAIL);
            log.error("沙盒支付校验失败：", e);
        }
        return payNotifyEntity;
    }


}
