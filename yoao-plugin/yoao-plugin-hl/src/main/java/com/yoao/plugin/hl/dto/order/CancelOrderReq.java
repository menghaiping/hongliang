package com.yoao.plugin.hl.dto.order;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:00
 */
@Data
@Tag(name = "取消订单请求参数")
public class CancelOrderReq extends BaseRequest implements Serializable {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description = "订单编号")
    private String orderCode;

    @Schema(description = "交易编号", required = true)
    private String orderTradeCode;

    @Schema(description = "取消原因")
    private String cancelReason;

    @Schema(description = "取消备注")
    private String cancelRemark;

}
