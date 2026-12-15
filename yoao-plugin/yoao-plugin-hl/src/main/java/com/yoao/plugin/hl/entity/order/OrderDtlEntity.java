package com.yoao.plugin.hl.entity.order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 15:37
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order_dtl")
@Tag(name = "OrderDtlDO对象", description = "订单明细主表")
public class OrderDtlEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "子订单编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "订单编号根据业务类型+商户拆分编号")
    @TableField(value = "order_code")
    private String orderCode;

    @Schema(description = "交易流水号")
    @TableField(value = "order_trade_code")
    private String orderTradeCode;

    @Schema(description = "产品名称")
    @TableField(value = "product_name")
    private String productName;

    @Schema(description = "产品编号")
    @TableField(value = "product_code")
    private String productCode;

    @Schema(description = "字典订单产品类型code如线下课程，线上课程")
    @TableField(value = "product_type")
    private String productType;

    @Schema(description = "购买数量")
    @TableField(value = "buy_num")
    private Integer buyNum;

    @Schema(description = "购买价格")
    @TableField(value = "buy_price")
    private Integer buyPrice;

    @Schema(description = "单价")
    @TableField(value = "unit_price")
    private Integer unitPrice;

    @Schema(description = "应收总金额")
    @TableField(value = "due_total_amount")
    private Integer dueTotalAmount;

    @Schema(description = "实收总金额")
    @TableField(value = "real_total_amount")
    private Integer realTotalAmount;

    @Schema(description = "优惠总金额")
    @TableField(value = "discounts_total_amount")
    private Integer discountsTotalAmount;

    @Schema(description = "购买人用户ID")
    @TableField(value = "buyer_customer_user_id")
    private Long buyerCustomerUserId;

    @Schema(description = "购买人code")
    @TableField(value = "buyer_customer_code")
    private String buyerCustomerCode;

    @Schema(description = "产品主图")
    @TableField(value = "product_img")
    private String productImg;

    @Schema(description = "微信道具id")
    @TableField(value = "product_id")
    private String productId;


}
