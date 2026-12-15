package com.yoao.plugin.hl.service.payment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yoao.boot.pay.entity.PaymentLogEntity;
import com.yoao.boot.pay.entity.PaymentNotifyLogEntity;
import com.yoao.boot.pay.service.PaymentLogService;
import com.yoao.plugin.hl.mapper.payment.PaymentLogMapper;
import com.yoao.plugin.hl.mapper.payment.PaymentNotifyLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


@Service
public class PaymentLogServiceImpl implements PaymentLogService {

    @Autowired
    private PaymentLogMapper paymentLogManager;
    @Autowired
    private PaymentNotifyLogMapper paymentNotifyLogManager;


    public PaymentLogEntity getPaymentLog(String payType, String tradeNo, Integer tradeType) {
        LambdaQueryWrapper<PaymentLogEntity> lambdaQueryWrapper = Wrappers.lambdaQuery(PaymentLogEntity.class);
        lambdaQueryWrapper.eq(PaymentLogEntity::getServiceType, payType)
                .eq(PaymentLogEntity::getTradeNo, tradeNo)
                .eq(PaymentLogEntity::getTradeType, tradeType)
                .orderByDesc(PaymentLogEntity::getId);
        return paymentLogManager.selectOne(lambdaQueryWrapper);
    }

    @Override
    public boolean saveOrUpdatePaymentLog(PaymentLogEntity paymentLogDO) {
        if (Objects.nonNull(paymentLogDO.getId())) {
            paymentLogManager.updateById(paymentLogDO);
        } else {
            paymentLogManager.insert(paymentLogDO);
        }
        return Boolean.TRUE;
    }


    public Boolean addNotifyLog(PaymentNotifyLogEntity paymentNotifyLogEntity) {
        return paymentNotifyLogManager.insert(paymentNotifyLogEntity) > 0;
    }

}
