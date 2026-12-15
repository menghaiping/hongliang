package com.yoao.plugin.hl.vo.order;


import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.constant.GlobalConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 基础订单抬头DTO
 *
 * @author oy
 */
@Getter
@Setter
@ToString
@Tag(name = "下单基础DTO")
public class BaseOrderDTO extends BaseRequest {


    private static final long serialVersionUID = -4429654968334298261L;

    @Schema(description = "订单编码,根据交易类型经营商户拆单生成,非必填，如果为空自动产生")
    private String code;

    @Schema(description = "交易流水号,非必填，自动产生")
    private String orderTradeCode;

    @Schema(description = "字典订单业务类型code线下课程购买、线下课程升级、降级、线下课期、卡分销、购卡、大脑币充值、课程钱包充值、线上课程订单，父code:116062913032128888508595", required = true)
    private String tradeType;

    @Schema(description = "字典订单来源类型，不传则默认主动下单")
    private String tradeSourceType;

    @Schema(description = "购买人用户ID", required = true)
    private Long buyerCustomerUserId;

    @Schema(description = "购买人code", required = true)
    private String buyerCustomerCode;

    @Schema(description = "订单应收总金额;非必填，默认为系统自动计算")
    private Integer dueTotalAmount;

    @Schema(description = "实收总金额;非必填，默认为系统自动计算")
    private Integer realTotalAmount;

    @Schema(description = "优惠总金额;非必填，默认为系统自动计算")
    private Integer discountsTotalAmount;

    @Schema(description = "待支付总金额;非必填，默认为系统自动计算")
    private Integer unpaidTotalAmount;

    @Schema(description = "已支付总金额;非必填，默认为系统自动计算")
    private Integer paidTotalAmount = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "订单日期", required = true)
    private LocalDateTime tradeDate;

    @Schema(description = "字典订单状态，包含审核状态、支付状态，已创建状态不可见；父code:116062919671198888639960", required = true)
    private String orderStatus;

    @Schema(description = "付款截止时间")
    private LocalDateTime payEndTime;

    @Schema(description = "可退款金额，非必填，默认0", required = false)
    private Integer refundTotalAmount = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "可退款数量，非必填，默认0")
    private Integer refundTotalNum = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "已退款金额，非必填，默认0")
    private Integer refundedTotalAmount = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "已退款数量，非必填，默认0")
    private Integer refundedTotalNum = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "买家备注")
    private String buyerRemarks;

    @Schema(description = "创建人", required = true)
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    //---------------------------订单模型关联结构--------------------------

    @Schema(description = "基础订单明细")
    @NotEmpty
    private List<? extends BaseOrderDtlDTO> orderDtlDTOList;

    @Schema(description = "是否插入交易单，主要用于控制如果存在多比订单用同一一个交易单的情况下不需要产生多个交易单")
    private Boolean isCreateOrderTradeDO = Boolean.TRUE;

    @Schema(description = "是否自动根据订单明细计算抬头相关金额")
    private Boolean isAutoCalculateOrderAmount = Boolean.TRUE;

    @Schema(description = "是否自动执行订单保存之后的后处理，默认为执行")
    private Boolean isAutoDoAfterAddOrderSet = Boolean.TRUE;

    @Schema(description = "产生购买费是否可退:isAutoCreateOrderDtlPurchaseFee为true的情况下才生效")
    private Boolean isOrderDtlPurchaseFeeRefund = Boolean.TRUE;


}
