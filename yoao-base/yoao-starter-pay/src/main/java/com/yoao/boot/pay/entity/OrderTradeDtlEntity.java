package com.yoao.boot.pay.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.pay.constanst.PaymentConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 14:15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order_trade_dtl")
@Tag(name = "OrderTradeDtlDO对象", description = "")
public class OrderTradeDtlEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "支付流水号")
    @TableField(value = "code")
    private String code;

    @Schema(description = "交易流水号")
    @TableField(value = "order_trade_code")
    private String orderTradeCode;

    @Schema(description = "订单编号")
    @TableField(value = "order_code")
    private String orderCode;

    @Schema(description = "交易名称")
    @TableField(value = "trade_name")
    private String tradeName;

    @Schema(description = "字典支付方式,同支付方式表")
    @TableField(value = "payment_mode_type")
    private String paymentModeType;

    @Schema(description = "支付商户唯一编码，用于后续退款追踪")
    @TableField(value = "payment_mch_no")
    private String paymentMchNo;

    @Schema(description = "字典已创建、待审核、审核不通过、待支付、支付成功")
    @TableField(value = "pay_status")
    private String payStatus;

    @Schema(description = "支付金额")
    @TableField(value = "pay_amount")
    private Integer payAmount;

    @Schema(description = "存时间戳，退款根据序号先进先出")
    @TableField(value = "pay_seq_no")
    private Long paySeqNo;

    @Schema(description = "支付总金额")
    @TableField(value = "paid_total_amount")
    private Integer paidTotalAmount;

    @Schema(description = "实付总金额")
    @TableField(value = "real_total_amount")
    private Integer realTotalAmount;

    @Schema(description = "待付总金额")
    @TableField(value = "unpaid_total_amount")
    private Integer unpaidTotalAmount;

    @Schema(description = "第三方交易流水号")
    @TableField(value = "out_trade_no")
    private String outTradeNo;

    @Schema(description = "支付请求参数")
    @TableField(value = "request_params")
    private String requestParams;

    @Schema(description = "支付返回参数")
    @TableField(value = "return_params")
    private String returnParams;

    @Schema(description = "支付回写信息")
    @TableField(value = "notify_params")
    private String notifyParams;

    @Schema(description = "付款人用户id")
    @TableField(value = "pay_customer_user_id")
    private Long payCustomerUserId;

    @Schema(description = "付款人客户编号")
    @TableField(value = "pay_customer_code")
    private String payCustomerCode;

    @Schema(description = "字典付款方类型个人、公司")
    @TableField(value = "payer_type")
    private String payerType;

    @Schema(description = "支付回写时间")
    @TableField(value = "notify_success_time")
    private LocalDateTime notifySuccessTime;

    @Schema(description = "字典是否已付款：是，否; 默认为否")
    @TableField(value = "is_have_paid")
    private String isHavePaid = PaymentConstant.DICT_NO;

    @Schema(description = "记录付款成功通知返回")
    @TableField(value = "notify_paid_return")
    private String notifyPaidReturn;


}
