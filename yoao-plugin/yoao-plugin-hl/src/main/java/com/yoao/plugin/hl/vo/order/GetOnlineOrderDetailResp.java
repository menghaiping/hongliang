package com.yoao.plugin.hl.vo.order;


import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: yqp
 * @Date: 2021/1/6 10:05
 */
@Data
@Tag(name = "线上课程订单详情-返回参数")
public class GetOnlineOrderDetailResp implements Serializable {
    private static final long serialVersionUID = 3279557190548000360L;

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单code")
    private String orderCode;

    @Schema(description = "下单日期")
    private String tradeDate;

    @Schema(description = "订单备注")
    private String buyerRemarks;

    @Schema(description = "下单人code")
    private String buyerCustomerCode;

    @Schema(description = "下单人")
    private String name;

    @Schema(description = "电话")
    private String mobile;

    @Schema(description = "订单来源")
    private String tradeSourceType;

    @Schema(description = "订单来源名称")
    private String tradeSourceTypeName;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "订单状态名称")
    private String orderStatusName;

    @Schema(description = "实收总金额")
    private Integer realTotalAmount;

    @Schema(description = "商品总价")
    private Integer dueTotalAmount;

    @Schema(description = "是否转增、字典父code:1596682955895228010358")
    private String isGiftShare;

    @Schema(description = "合计支付")
    private Integer sumAmount;

    @Schema(description = "待确认支付")
    private Integer waitAmount;

    @Schema(description = "订单明细")
    private List<OnlineOrderResp> onlineOrderDto;

    @Schema(description = "付款明细")
    private List<OrderTradeDtlResp> orderTradeDto;

}
