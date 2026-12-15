package com.yoao.plugin.hl.vo.order;


import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 功能描述
 *
 * @author xl
 * @date 2020/12/10 11:35
 */
@Data
@Tag(name="新增订单通用返回参数")
public class AddOrderCurrentResp implements Serializable {

    private static final long serialVersionUID = -3276235826574352960L;

    @Schema(description = "订单交易编号")
    private String orderTradeCode;

    @Schema(description  = "订单待支付金额")
    private Integer unpaidTotalAmount;

    @Schema(description  = "订单详情")
    private List<OrderDetailDTO> orderDetail;

}
