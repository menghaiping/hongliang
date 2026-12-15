package com.yoao.plugin.hl.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: yqp
 * @Date: 2021/1/6 11:26
 */
@Data
@Tag(name = "支付明细")
public class OrderTradeDtlDTO implements Serializable {
    private static final long serialVersionUID = 1847607229221263030L;

    @Schema(description = "支付流水号")
    private String code;

    @Schema(description = "交易流水号")
    private String orderTradeCode;

    @Schema(description = "支付时间")
    private Long paySeqNo;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "字典交易终端、父：116062920240728888283445")
    private String tradeTerminal;

    @Schema(description = "字典交易终端名称")
    private String tradeTerminalName;

    @Schema(description = "字典支付方式,同支付方式表、父：1202012311531038888936808")
    private String paymentModeType;

    @Schema(description = "支付方式名称")
    private String paymentModeTypeName;

    @Schema(description = "实付总金额")
    private Integer realTotalAmount;

    @Schema(description = "支付金额")
    private Integer payAmount;

    @Schema(description = "付款户名")
    private String payerAccountName;

    @Schema(description = "付款账号")
    private String payerAccountNo;

    @Schema(description = "付款凭证")
    private String imgVoucher;

    @Schema(description = "外部流水号")
    private String outTradeNo;

    @Schema(description = "支付状态、父：1202012151425148888310175")
    private String payStatus;

    @Schema(description = "支付状态名称")
    private String payStatusName;

    @Schema(description = "分摊金额")
    private Integer apportionAmount;

    @Schema(description = "付款方类型")
    private String payerType;

    @Schema(description = "进账银行")
    private String incomeBank;

}
