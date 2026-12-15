package com.yoao.plugin.hl.dto.payment;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

/**
 * 支付成功通知请求参数
 *
 * @author xl
 * @date 2020/12/15 14:56
 */
@Data
@Tag(name="支付成功通知请求参数")
public class PaymentNotifyReq extends BaseRequest {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description= "支付流水编号",required = true)
    private String orderTradeDtlCode;

    @Schema(description= "字典支付方式,同支付方式表")
    private String paymentModeType;

    @Schema(description= "支付方式编号")
    private String paymentModeCode;

    @Schema(description= "支付商户唯一编码，用于后续退款追踪")
    private String paymentMchNo;

    @Schema(description= "支付金额")
    private Integer payAmount;

    @Schema(description= "字典交易终端0、未知1、ios2、安卓3、H54、小程序")
    private String tradeTerminal;

    @Schema(description= "第三方交易流水号")
    private String outTradeNo;

    @Schema(description= "支付请求参数")
    private String requestParams;

    @Schema(description= "支付返回参数")
    private String returnParams;

    @Schema(description= "支付回写信息")
    private String notifyParams;

    @Schema(description= "支付凭证编号")
    private String paymentVoucherCode;

}
