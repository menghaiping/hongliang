package com.yoao.boot.pay.service;


import com.yoao.boot.pay.entity.PaymentLogEntity;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 13:21
 */
public interface PaymentLogService {


    PaymentLogEntity getPaymentLog(String payType, String tradeNo, Integer tradeType);


    boolean saveOrUpdatePaymentLog(PaymentLogEntity paymentLogDO);
}
