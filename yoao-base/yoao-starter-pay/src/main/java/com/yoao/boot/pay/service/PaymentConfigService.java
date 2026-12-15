package com.yoao.boot.pay.service;


import com.yoao.boot.pay.entity.PaymentConfigEntity;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 13:21
 */
public interface PaymentConfigService {


    PaymentConfigEntity getPaymentConfig(String code);


    PaymentConfigEntity getPaymentConfigById(Long id);
}
