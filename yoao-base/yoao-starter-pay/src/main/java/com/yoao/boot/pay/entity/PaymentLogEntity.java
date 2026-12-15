package com.yoao.boot.pay.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author oy
 * @since 2021-01-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_payment_log")
@Tag(name = "PaymentLogDO对象", description = "")
public class PaymentLogEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "支付流水号")
    @TableField(value = "code")
    private String code;

    @Schema(description = "用户编码")
    @TableField(value = "user_code")
    private String userCode;

    @Schema(description = "服务名")
    @TableField(value = "service_name")
    private String serviceName;

    @Schema(description = "服务类型,alipay,wechat")
    @TableField(value = "service_type")
    private String serviceType;

    @Schema(description = "支付类型的主键ID")
    @TableField(value = "payment_id")
    private Long paymentId;

    @Schema(description = "1、支付 2、退款")
    @TableField(value = "trade_type")
    private Integer tradeType;

    @Schema(description = "金额（分）")
    @TableField(value = "amount")
    private Integer amount;

    @Schema(description = "币种")
    @TableField(value = "ccy")
    private String ccy;

    @Schema(description = "交易单明细编号")
    @TableField(value = "trade_no")
    private String tradeNo;

    @Schema(description = "订单名称")
    @TableField(value = "trade_name")
    private String tradeName;

    @Schema(description = "订单开始时间")
    @TableField(value = "trade_begin_time")
    private LocalDateTime tradeBeginTime;

    @Schema(description = "订单过期时间")
    @TableField(value = "trade_end_time")
    private LocalDateTime tradeEndTime;

    @Schema(description = "订单结束时间")
    @TableField(value = "trade_expire_time")
    private LocalDateTime tradeExpireTime;

    @Schema(description = "支付时间")
    @TableField(value = "trade_pay_time")
    private LocalDateTime tradePayTime;

    @Schema(description = "COMMENT '0 INIT 1 SUCCESS 2 FAILURE 3 CLOSED")
    @TableField(value = "status")
    private String status;

    @TableField(value = "request_params")
    private String requestParams;

    @TableField(value = "response_params")
    private String responseParams;

    @Schema(description = "响应时间,第三方收款方处理通知结果时间")
    @TableField(value = "response_time")
    private LocalDateTime responseTime;

    @Schema(description = "返回给客户端的参数")
    @TableField(value = "return_params")
    private String returnParams;

    @Schema(description = "返回编码")
    @TableField(value = "result_code")
    private String resultCode;

    @Schema(description = "返回结果")
    @TableField(value = "result_msg")
    private String resultMsg;

    @Schema(description = "消息队列状态")
    @TableField(value = "mq_status")
    private String mqStatus;

    @Schema(description = "退款单号")
    @TableField(value = "refund_no")
    private String refundNo;

    @Schema(description = "第三方退款单号")
    @TableField(value = "third_refund_no")
    private String thirdRefundNo;

    @Schema(description = "订单第三方校验返回参数")
    @TableField(value = "verified_response_params")
    private String verifiedResponseParams;

    @Schema(description = "商户编码")
    @TableField(value = "mch_id")
    private String mchId;

    @Schema(description = "付款账户")
    @TableField(value = "payment_config_code")
    private String paymentConfigCode;


}
