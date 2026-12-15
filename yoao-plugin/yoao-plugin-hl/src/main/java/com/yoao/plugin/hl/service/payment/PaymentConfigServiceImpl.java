package com.yoao.plugin.hl.service.payment;

import com.yoao.boot.pay.entity.PaymentConfigEntity;
import com.yoao.boot.pay.service.PaymentConfigService;
import com.yoao.plugin.hl.mapper.payment.PaymentConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class PaymentConfigServiceImpl implements PaymentConfigService {

    @Autowired
    private PaymentConfigMapper paymentConfigMapper;

    @Override
    public PaymentConfigEntity getPaymentConfig(String code) {
        return paymentConfigMapper.selectByCode(code);
    }

    @Override
    public PaymentConfigEntity getPaymentConfigById(Long id) {
        return paymentConfigMapper.selectById(id);
    }


}
