package com.yoao.boot.pay.service;


import com.yoao.boot.pay.dto.PaymentResultDTO;
import com.yoao.boot.pay.entity.PaymentConfigEntity;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 13:21
 */
public interface OrderTradeDtlService {


    Boolean updateByCode(String code,
                         String notifyParam,
                         String outTradeNo);

    void paySuccessRefreshData(String tradeDtlCode, boolean isRrefreshDtl);

    void saveNxPaymentResult(PaymentResultDTO paymentResultDTO);
}
