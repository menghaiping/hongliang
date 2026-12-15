package com.yoao.plugin.hl.vo.order;


import com.yoao.boot.constant.GlobalConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 基础订单明细DTO
 * @author oy
 */
@Data
public class BaseOrderDtlDTO implements Serializable {


    @Schema(description = "子订单编码")
    private String code;

    @Schema(description = "订单编号根据业务类型+商户拆分编号")
    private String orderCode;

    @Schema(description = "交易流水号")
    private String orderTradeCode;
    
    @Schema(description = "产品名称",required = true)
    private String productName;
    
    @Schema(description = "产品编号",required = true)
    private String productCode;
    
    @Schema(description = "字典订单产品类型code如线下课程，线上课程；父code:1202012081414008888841600",required = true)
    private String productType;
    
    @Schema(description = "购买数量",required = true)
    private Integer buyNum ;

    @Schema(description = "购买价格",required = true)
    private Integer buyPrice;

    @Schema(description = "单价",required = true)
    private Integer unitPrice;

    @Schema(description = "应收总金额，非必填自动计算：根据buyNum*unitPrice")
    private Integer dueTotalAmount;

    @Schema(description = "实收总金额，非必填自动计算：根据buyNum*buyPrice")
    private Integer realTotalAmount;

    @Schema(description = "优惠总金额，非必填自动计算： DueTotalAmount - RealTotalAmount")
    private Integer discountsTotalAmount;
    
    @Schema(description = "可退款金额")
    private Integer refundAmount = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "可退款数量")
    private Integer refundNum = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "已退款金额")
    private Integer refundedAmount = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "已退款数量")
    private Integer refundedNum = GlobalConstant.Number.ZERO_INT;
    
    @Schema(description = "购买人用户ID",required = true)
    private Long buyerCustomerUserId;

    @Schema(description = "购买人code",required = true)
    private String buyerCustomerCode;

    @Schema(description = "创建人",required = true)
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "产品主图",required = true)
    private String productImg;
    
    @Schema(description = "待支付总金额,非必填自动计算")
    private Integer unpaidTotalAmount;

    @Schema(description = "已支付总金额")
    private Integer paidTotalAmount;

    @Schema(description = "微信道具id")
    private String productId;



}
