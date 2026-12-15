package com.yoao.plugin.hl.entity.order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @description:
 * @author cc
 * @date 2026/9/10 15:34
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order")
@Tag(name = "OrderDO对象", description = "订单表")
public class OrderEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单编码,根据交易类型经营商户拆单生成")
    @TableField(value = "code")
    private String code;

    @Schema(description = "交易流水号")
    @TableField(value = "order_trade_code")
    private String orderTradeCode;

    @Schema(description = "字典订单业务类型code线下课程购买、线下课程升级、降级、线下课期、卡分销、购卡、大脑币充值、课程钱包充值、线上课程订单")
    @TableField(value = "trade_type")
    private String tradeType;

    @Schema(description = "字典订单来源类型，主动下单、客服下单、现场录单、导入订单")
    @TableField(value = "trade_source_type")
    private String tradeSourceType;

    @Schema(description = "购买人用户ID")
    @TableField(value = "buyer_customer_user_id")
    private Long buyerCustomerUserId;

    @Schema(description = "购买人code")
    @TableField(value = "buyer_customer_code")
    private String buyerCustomerCode;

    @Schema(description = "订单应收总金额")
    @TableField(value = "due_total_amount")
    private Integer dueTotalAmount;

    @Schema(description = "实收总金额")
    @TableField(value = "real_total_amount")
    private Integer realTotalAmount;

    @Schema(description = "优惠总金额")
    @TableField(value = "discounts_total_amount")
    private Integer discountsTotalAmount;

    @Schema(description = "待支付总金额")
    @TableField(value = "unpaid_total_amount")
    private Integer unpaidTotalAmount;

    @Schema(description = "已支付总金额")
    @TableField(value = "paid_total_amount")
    private Integer paidTotalAmount;

    @Schema(description = "订单日期")
    @TableField(value = "trade_date")
    private LocalDateTime tradeDate;

    @Schema(description = "字典订单状态，包含审核状态、支付状态，已创建状态不可见")
    @TableField(value = "order_status")
    private String orderStatus;

    @Schema(description = "付款截止时间")
    @TableField(value = "pay_end_time")
    private LocalDateTime payEndTime;

    @Schema(description = "买家备注")
    @TableField(value = "buyer_remarks")
    private String buyerRemarks;

    @Schema(description = "字典取消原因")
    @TableField(value = "cancel_reason")
    private String cancelReason;

    @Schema(description = "取消备注")
    @TableField(value = "cancel_remarks")
    private String cancelRemarks;

    @Schema(description = "推送微信发货状态，公共是否，默认否")
    @TableField(value = "wechat_push_status")
    private String wechatPushStatus;

    @Schema(description = "推送微信发货失败原因")
    @TableField(value = "wechat_push_fail_desc")
    private String wechatPushFailDesc;

    @Schema(description = "微信侧结算时间")
    @TableField(value = "settlement_time")
    private LocalDateTime settlementTime;

    @Schema(description = "微信侧确认收货时间")
    @TableField(value = "confirm_receive_time")
    private LocalDateTime confirmReceiveTime;

}
