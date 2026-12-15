package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * <p>
 * 移动端-我的订单详情
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@Tag(name = "移动端-我的订单详情")
public class GetMyOrderDetailResp {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单编码（订单编号）")
    private String orderCode;

    @Schema(description = "交易流水号")
    private String orderTradeCode;

    @Schema(description = "下单时间")
    @DateTimeFormat
    private LocalDateTime tradeDate;

    @Schema(description = "订单业务类型")
    private String tradeType;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "订单状态名称")
    private String orderStatusName;

    @Schema(description = "订单实收总金额（分）")
    private Integer realTotalAmount;

    @Schema(description = "订单明细编码")
    private String orderDtlCode;

    @Schema(description = "产品编号（课程编码）")
    private String productCode;

    @Schema(description = "产品名称（订单快照）")
    private String productName;

    @Schema(description = "产品主图（订单快照）")
    private String productImg;

    @Schema(description = "课程标题")
    private String title;

    @Schema(description = "课程名称")
    private String name;

    @Schema(description = "课程主图")
    private String imgMain;

    @Schema(description = "单价（分）")
    private Integer unitPrice;

    @Schema(description = "购买价格（分）")
    private Integer buyPrice;

    @Schema(description = "购买数量")
    private Integer buyNum;

}
