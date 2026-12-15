package com.yoao.plugin.customer.vo.mobile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 移动端-推广订单列表项（客户身份）。
 * <p>当前客户作为分享人带来的订单。</p>
 */
@Data
@Schema(description = "移动端-推广订单列表项（客户身份）")
public class MobileCustomerPromotionOrderView {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编码")
    private String orderCode;

    @Schema(description = "购买人姓名")
    private String buyerName;

    @Schema(description = "购买人手机号(脱敏)")
    private String buyerPhone;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "订单状态名称")
    private String orderStatusName;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "课程图片")
    private String courseImg;

    @Schema(description = "课程价格(元)")
    private BigDecimal price;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "下单时间")
    private LocalDateTime orderTime;
}
