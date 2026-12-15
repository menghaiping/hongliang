package com.yoao.plugin.hl.entity.payment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.plugin.hl.constant.CommonConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 订单交易表
 * </p>
 *
 * @author xl
 * @since 2020-11-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order_trade")
@Tag(name="OrderTradeDO对象", description="订单交易表")
public class OrderTradeEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description= "交易流水编号")
    @TableField(value = "code")
    private String code;

    @Schema(description= "交易应收总金额")
    @TableField(value = "due_total_amount")
    private Integer dueTotalAmount;

    @Schema(description= "交易实收总金额")
    @TableField(value = "real_total_amount")
    private Integer realTotalAmount;

    @Schema(description= "交易优惠总金额")
    @TableField(value = "discounts_total_amount")
    private Integer discountsTotalAmount;

    @Schema(description= "待支付总金额")
    @TableField(value = "unpaid_total_amount")
    private Integer unpaidTotalAmount;

    @Schema(description= "已支付总金额")
    @TableField(value = "paid_total_amount")
    private Integer paidTotalAmount;

    @Schema(description= "购买人用户ID")
    @TableField(value = "buyer_customer_user_id")
    private Long buyerCustomerUserId;

    @Schema(description= "购买人code")
    @TableField(value = "buyer_customer_code")
    private String buyerCustomerCode;

    @Schema(description= "订单日期")
    @TableField(value = "trade_date")
    private LocalDateTime tradeDate;

    @Schema(description= "付款截止时间")
    @TableField(value = "pay_end_time")
    private LocalDateTime payEndTime;

    @Schema(description= "字典交易状态，已创建、待支付、支付中、支付完成")
    @TableField(value = "trade_status")
    private String tradeStatus;

    @Schema(description= "异常状态,正常、异常")
    @TableField(value = "fail_status")
    private String failStatus;

    @Schema(description= "异常原因")
    @TableField(value = "fail_reason")
    private String failReason;

    @Schema(description= "最后一次支付成功时间")
    @TableField(value = "last_success_time")
    private LocalDateTime lastSuccessTime;

    @Schema(description= "实际支付状态")
    @TableField(value = "real_pay_status")
    private String realPayStatus = CommonConstant.DICT_ORDER_TRADE_REAL_PAY_STATUS_BE_PAID;

    @Schema(description= "实际支付金额")
    @TableField(value = "real_pay_amount")
    private Integer realPayAmount;

}
