package com.yoao.boot.pay.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.mq.MessageDestination;
import com.yoao.boot.mq.RocketMqMessageService;
import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.dto.PaymentResultDTO;
import com.yoao.boot.pay.entity.PaymentConfigEntity;
import com.yoao.boot.pay.entity.PaymentLogEntity;
import com.yoao.boot.pay.request.PayNotifyEntity;
import com.yoao.boot.pay.request.PayReq;
import com.yoao.boot.pay.request.PaymentRequestEntity;
import com.yoao.boot.pay.request.PaymentResponseEntity;
import com.yoao.boot.pay.response.PayResp;
import com.yoao.boot.pay.response.Response;
import com.yoao.boot.pay.service.OrderTradeDtlService;
import com.yoao.boot.pay.service.PaymentConfigService;
import com.yoao.boot.pay.service.PaymentLogService;
import com.yoao.boot.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 13:57
 */
@Slf4j
@Service
public class AbstractPayServiceImpl {

    @Autowired
    private PaymentLogService paymentLogService;
    @Autowired
    private PaymentConfigService paymentConfigService;
    @Autowired
    private OrderTradeDtlService orderTradeDtlService;
    @Autowired
    private RocketMqMessageService rocketMqMessageService;

    private static final MessageDestination ORDER_PAY_SUCCESS =
            new MessageDestination("order-topic", "order-pay-success");

    /**
     * @param payReq
     * @return {@link PaymentRequestEntity}
     * @description:
     * @author cc
     * @date 2026/9/10 13:57
     */
    protected PaymentRequestEntity buildPaymentRequestEntity(PayReq payReq) {
        /*
         后期需要增加支付校验逻辑
         1.订单是否存在
         2.订单金额不能为负数
         */
        if (Objects.isNull(payReq.getOrderAmount()) || payReq.getOrderAmount() < 0) {
            throw new BizException("支付金额不能为负数");
        }
        //默认
        PaymentConfigEntity paymentConfigEntity = paymentConfigService.getPaymentConfig(payReq.getPayConfigCode());

        log.debug("payment config:{}", JSON.toJSONString(paymentConfigEntity));
        PaymentRequestEntity paymentRequestEntity = new PaymentRequestEntity();
        paymentRequestEntity.setTotalFee(payReq.getOrderAmount());
        paymentRequestEntity.setPaymentConfigEntity(paymentConfigEntity);
        paymentRequestEntity.setPayReq(payReq);
        paymentRequestEntity.setPayEndTime(payReq.getPayEndTime());
        return paymentRequestEntity;
    }

    protected PaymentLogEntity getpaymentLogEntity(String payType, String tradeNo, Integer tradeType) {
        PaymentLogEntity paymentLogEntity = paymentLogService.getPaymentLog(payType, tradeNo, tradeType);
        if (Objects.isNull(paymentLogEntity)) {
            paymentLogEntity = new PaymentLogEntity();
        }
        return paymentLogEntity;
    }


    public PayResp payment(PayReq payReq) {
        log.debug("请求支付开始，请求参数:{}", JSON.toJSONString(payReq));
        //构建支付相关参数组件
        PaymentRequestEntity paymentRequestEntity = this.buildPaymentRequestEntity(payReq);
        //生成支付日志
        PaymentLogEntity paymentLogEntity = this.getpaymentLogEntity(payReq.getPayType(), payReq.getOrderNo(), PaymentConstant.TRADE_TYPE_PAY);
        PayResp payResp = new PayResp();
        log.debug("-------获取支付参数-------{}", JSON.toJSON(paymentLogEntity));
        try {
            // 第三方支付，差异化请求返回相关的结果
            PaymentResponseEntity paymentResponseEntity = this.processPayment(paymentRequestEntity);
            log.debug("-------获取支付第三方支付参数-------{}", JSON.toJSON(paymentResponseEntity));
            JSONObject responseParams = paymentResponseEntity.getResponseParams();
            if (PaymentConstant.STATUS_PAY_SUCCESS.equals(paymentResponseEntity.getResultCode())) {
                //返回前端支付参数
                payResp.setPb(paymentResponseEntity.getReturnParams());
                payResp.setUrl(paymentRequestEntity.getPaymentConfigEntity().getReturnUrl());
                /*if(StringUtils.isNotBlank(paymentResponseEntity.getQrCode())){
                    QRcodeReq qrCodeReq=new QRcodeReq();
                    qrCodeReq.setContent(paymentResponseEntity.getQrCode());
                    payResp.setCodeUrl(fileUploadFeignApi.qrcode(qrCodeReq).data());
                }*/
                payResp.setResponse(new Response(PaymentConstant.PayResponse.RESULT_CODE_SUCCESS, PaymentConstant.STATUS_PAY_SUCCESS));
            } else {
                payResp.setResponse(new Response(PaymentConstant.PayResponse.RESULT_CODE_FAIL, paymentResponseEntity.getReturnMsg()));
            }
            String returnParams = paymentResponseEntity.getReturnParams();
            if (StringUtils.isNotBlank(paymentResponseEntity.getCcy())) {
                paymentLogEntity.setCcy(paymentResponseEntity.getCcy());
            }
            paymentLogEntity.setReturnParams(returnParams);
            paymentLogEntity.setRequestParams(paymentResponseEntity.getRequestParams());
            paymentLogEntity.setResponseParams(Objects.nonNull(responseParams) ? responseParams.toJSONString() : "");
            paymentLogEntity.setResultCode(paymentResponseEntity.getResultCode());
            paymentLogEntity.setResultMsg(paymentResponseEntity.getReturnMsg());
            //支付还是退款
            paymentLogEntity.setTradeType(PaymentConstant.TRADE_TYPE_PAY);
            paymentLogEntity.setPaymentConfigCode(paymentRequestEntity.getPaymentConfigEntity().getCode());

        } catch (Exception e) {
            paymentLogEntity.setResultCode(PaymentConstant.STATUS_PAY_FAIL);
            paymentLogEntity.setResultMsg(e.getMessage());
            log.error("支付失败，错误消息：{},错误详情：", e.getMessage(), e);
            log.debug(">>>> pay error, request obj:{} <<<<", JSONObject.toJSON(paymentRequestEntity));
            e.printStackTrace();
        } finally {
            //更新日志内容
            this.mergepaymentLogEntity(paymentLogEntity, paymentRequestEntity);
        }
        return payResp;
    }

    protected void mergepaymentLogEntity(PaymentLogEntity paymentLogEntity, PaymentRequestEntity paymentRequestEntity) {
        PayReq payReq = paymentRequestEntity.getPayReq();
        PaymentConfigEntity paymentConfigEntity = paymentRequestEntity.getPaymentConfigEntity();
        if (StringUtils.isBlank(paymentLogEntity.getCode())) {
            paymentLogEntity.setCode(CodeGenerator.PAYMENT_LOG.getCode());
        }
        paymentLogEntity.setTradeNo(payReq.getOrderNo());
        paymentLogEntity.setAmount(payReq.getOrderAmount());
        paymentLogEntity.setTradeName(payReq.getOrderName());
        paymentLogEntity.setServiceName(paymentConfigEntity.getName());
        paymentLogEntity.setServiceType(paymentConfigEntity.getPaymentModeType());
        paymentLogEntity.setPaymentId(paymentConfigEntity.getId());
        paymentLogEntity.setTradeBeginTime(LocalDateTime.now());
        paymentLogEntity.setTradeType(PaymentConstant.TRADE_TYPE_PAY);
        paymentLogEntity.setStatus(PaymentConstant.LOG_STATUS_INIT);

        paymentLogService.saveOrUpdatePaymentLog(paymentLogEntity);
    }


    /**
     * @param paymentRequestEntity
     * @return {@link PaymentResponseEntity}
     * @description: 第三方发起支付抽象方法，根据请求参数返回第三方支付的响应结果
     * @author cc
     * @date 2026/9/10 13:56
     */
    protected PaymentResponseEntity processPayment(PaymentRequestEntity paymentRequestEntity) throws Exception {
        return null;
    }

    /**
     * @param payNotifyEntity
     * @param postBody
     * @param payType
     * @param heads
     * @return {@link PayNotifyEntity}
     * @description: 第三方支付的回调方法
     * @author cc
     * @date 2026/9/10 13:56
     */
    protected PayNotifyEntity processNotify(PayNotifyEntity payNotifyEntity, String postBody, String payType, Map<String, String> heads) throws Exception {
        return null;
    }

    /**
     * 默认是支付的，初了苹果支付
     *
     * @return
     */
    public boolean supportRefund() {
        return Boolean.FALSE;
    }

    public PayNotifyEntity notify(String postBody, String payType, Map<String, String> heads) {
        //1.回调校验
        log.info("支付类型:{},回调参数:{}", payType, postBody);
        PayNotifyEntity notifyEntity = new PayNotifyEntity();
        if (StringUtils.isEmpty(postBody)) {
            log.warn("postBody content error");
            return notifyEntity;
        }
        PaymentLogEntity paymentLogEntity = new PaymentLogEntity();
        try {
            //2.第三方回调处理,需要差异化解析和签名校验处理
            notifyEntity = this.processNotify(notifyEntity, postBody, payType, heads);
            log.info("回调处理返回参数：{}", JSON.toJSONString(notifyEntity));
            //校验返回参数
            paymentLogEntity.setVerifiedResponseParams(notifyEntity.getVerifiedResponseParams());
            String status = notifyEntity.getLogStatus();
            //4.更新日志,针对已处理的重复请求不更新,重复判断
            if (Objects.nonNull(notifyEntity.getLogId()) &&
                    (PaymentConstant.LOG_STATUS_INIT.equals(status) || StringUtils.isBlank(status))) {
                paymentLogEntity.setMqStatus(PaymentConstant.PAY_MQ_STATUS_SEND);
                LocalDateTime payTime = DateUtil.dateToLocalDateTime(notifyEntity.getPayTime());
                paymentLogEntity.setId(notifyEntity.getLogId());
                paymentLogEntity.setTradePayTime(payTime);
                paymentLogEntity.setStatus(PaymentConstant.LOG_STATUS_SUCCESS);
                //paymentLogDo.setId(notifyEntity.getLogId());
                paymentLogEntity.setResponseParams(postBody);
                paymentLogService.saveOrUpdatePaymentLog(paymentLogEntity);
                //支付成功出新交易单的支付信息
                if (PaymentConstant.PayResponse.RESULT_CODE_SUCCESS.equals(notifyEntity.getResponse().getResultCode())) {
                    succeedNotify(notifyEntity);
                }
            }
        } catch (Exception e) {
            notifyEntity.setNotifyResult(PaymentConstant.STATUS_PAY_FAIL);
            log.error("支付失败,失败原因：", e);
        }
        //TODO  支付通知失败后的补救措施，可能存在如下情形 1.发送队列不成功情况下  2.支付处理逻辑异常情况
        return notifyEntity;
    }

    public void succeedNotify(PayNotifyEntity notifyEntity) {
        try {
            orderTradeDtlService.updateByCode(notifyEntity.getTradeNo(), JSON.toJSONString(notifyEntity), notifyEntity.getPayNo());
            //异步发送队列
            orderTradeDtlService.paySuccessRefreshData(notifyEntity.getTradeNo(), false);
        } catch (Exception e) {
            log.error("支付成功更新信息失败：", e);
        }

        this.sendOrderSuccessToMq(notifyEntity);

        //轮询放入缓存
        PaymentResultDTO paymentResultDTO = new PaymentResultDTO();
        paymentResultDTO.setRealPayResult(Boolean.TRUE);
        paymentResultDTO.setBizProcessResult(Boolean.FALSE);
        paymentResultDTO.setOrderTradeDtlCode(notifyEntity.getTradeNo());
        orderTradeDtlService.saveNxPaymentResult(paymentResultDTO);

    }

    private boolean sendOrderSuccessToMq(PayNotifyEntity notifyEntity) {
        log.info("sendByTopicReq 发送:{}", JSON.toJSONString(notifyEntity));
        rocketMqMessageService.asyncPublish(ORDER_PAY_SUCCESS, "ORDER_PAY_SUCCESS", JSON.toJSONString(notifyEntity));
        return Boolean.TRUE;
    }
}
