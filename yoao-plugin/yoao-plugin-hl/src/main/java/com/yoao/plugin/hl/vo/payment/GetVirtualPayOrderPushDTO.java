package com.yoao.plugin.hl.vo.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

@Tag(name = "虚拟支付(米大师xpay)订单推送信息 - DTO")
@Data
public class GetVirtualPayOrderPushDTO implements Serializable {

    private static final long serialVersionUID = -8361742931013662885L;

    @Schema(description = "订单code")
    private String code;

    @Schema(description = "微信侧用户id")
    private String openid;

    @Schema(description = "订单类型")
    private String tradeType;

    @Schema(description = "发货方式")
    private String chooseDeliveryType;

    @Schema(description = "原支付交易对应的微信订单号")
    private String outTradeNo;

    @Schema(description = "小程序id")
    private String appId;

    @Schema(description = "支付明细code")
    private String orderTradeDtlCode;

    @Schema(description = "订单状态")
    private String orderStatus;

}
