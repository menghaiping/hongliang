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
 * @since 2022-12-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_payment_notify_log")
@Tag(name = "PaymentNotifyLogDO对象", description = "")
public class PaymentNotifyLogEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商户发起支付code")
    @TableField(value = "trade_code")
    private String tradeCode;

    @Schema(description = "第三方交易流水code")
    @TableField(value = "out_trade_code")
    private String outTradeCode;

    @Schema(description = "回调时间")
    @TableField(value = "notify_time")
    private LocalDateTime notifyTime;

    @Schema(description = "支付类型")
    @TableField(value = "pay_type")
    private String payType;

    @Schema(description = "回调请求内容")
    @TableField(value = "post_body")
    private String postBody;

    @Schema(description = "回调请求头")
    @TableField(value = "heads")
    private String heads;

    @Schema(description = "回调处理结果")
    @TableField(value = "notify_result")
    private String notifyResult;

    @Schema(description = "错误日志")
    @TableField(value = "error_msg")
    private String errorMsg;

}
