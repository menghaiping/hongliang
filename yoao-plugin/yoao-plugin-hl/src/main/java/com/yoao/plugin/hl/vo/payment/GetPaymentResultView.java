package com.yoao.plugin.hl.vo.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

@Data
@Tag(name="PaymentResultDTO", description="第三方支付结果，用于轮询")
public class GetPaymentResultView implements Serializable {

    @Schema(description= "交易明细单号")
    private String orderTradeDtlCode;

    @Schema(description= "第三方实际支付结果")
    private Boolean realPayResult = Boolean.FALSE;

    @Schema(description= "支付后业务权益处理的结果，涉及到分摊、订单权益等处理")
    private Boolean bizProcessResult = Boolean.FALSE;

}
