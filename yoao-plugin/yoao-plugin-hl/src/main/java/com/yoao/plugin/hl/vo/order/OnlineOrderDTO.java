package com.yoao.plugin.hl.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * @author yqp
 * @since 2020-1-11
 */
@Data
@Tag(name = "订单商品明细")
public class OnlineOrderDTO implements Serializable {
    private static final long serialVersionUID = 5352433080534037873L;

    @Schema(description = "订单明细code")
    private String orderDtlCode;

    @Schema(description = "产品主图")
    private String productImg;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "产品类型")
    private String subProductType;

    @Schema(description = "产品类型名称")
    private String subProductTypeName;

    @Schema(description = "产品编号")
    private String productCode;

    @Schema(description = "单价")
    private Integer unitPrice;

    @Schema(description = "购买价格")
    private Integer buyPrice;

    @Schema(description = "购买数量")
    private Integer buyNum;

    @Schema(description = "机构logo")
    private String orgImg;

    @Schema(description = "机构名称")
    private String orgName;

    @Schema(description = "线上课程类型")
    private String studyType;

    @Schema(description = "订单状态")
    private String orderStatus;
}
