package com.yoao.plugin.hl.dto.payment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.plugin.hl.constant.CommonConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 订单支付明细请求参数
 *
 * @author xl
 * @date 2020/12/15 10:02
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Tag(name = "新增订单支付明细请求参数")
public class AddOrderTradeDtlReq extends BaseRequest {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description = "交易明细单号编码")
    private String customTradeDtlCode;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "订单交易编号", required = true)
    private String orderTradeCode;

    @Schema(description = "客户编号")
    private String customerCode;

    @Schema(description = "字典支付方式,同支付方式表")
    private String paymentModeType;

    @Schema(description = "交易名称")
    private String tradeName;

    @Schema(description = "支付总金额")
    private Integer paidTotalAmount;

    @Schema(description = "实付总金额")
    private Integer realTotalAmount = GlobalConstant.Number.ZERO_INT;

    @Schema(description = "字典是否需要审核,初始化为否")
    private String isRequireAudit = CommonConstant.YES;

    @Schema(description = "支付状态")
    private String payStatus;

    @Schema(description = "字典付款方类型个人、公司")
    private String payerType;

    @Schema(description = "付款人用户id")
    @TableField(value = "pay_customer_user_id")
    private Long payCustomerUserId;

    @Schema(description = "付款人客户编号")
    @TableField(value = "pay_customer_code")
    private String payCustomerCode;

    @Schema(description = "支付回写时间")
    @TableField(value = "notify_success_time")
    private LocalDateTime notifySuccessTime;

    @Schema(description = "字典是否已付款：是，否；默认为为否")
    private String isHavePaid;

    //----用于区分是否是继续支付的场景
    @Schema(description = "是否继续支付，默认情况下为false")
    private Boolean isContinueToPay = Boolean.FALSE;


}
