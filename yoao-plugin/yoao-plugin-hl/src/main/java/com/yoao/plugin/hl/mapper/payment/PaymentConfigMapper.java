package com.yoao.plugin.hl.mapper.payment;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.boot.pay.entity.PaymentConfigEntity;
import com.yoao.plugin.hl.vo.payment.GetPaymentModeListResp;

import java.util.List;


public interface PaymentConfigMapper extends YoaoBaseMapper<PaymentConfigEntity> {


    List<GetPaymentModeListResp> getPaymentModeList();

}
