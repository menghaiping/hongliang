package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * 功能描述
 *
 * @author xl
 * @date 2020/12/8 9:36
 */
@Data
@Tag(name = "订单产品信息")
public class GetOrderProductDetailView implements Serializable {
    private static final long serialVersionUID = -1622870587755153335L;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "产品编号")
    private String productCode;

    @Schema(description = "字典订单产品类型code如线下课程，线上课程")
    private String productType;

    @Schema(description = "购买价格(单价)")
    private Integer buyPrice;

    @Schema(description = "单价(原价)")
    private Integer unitPrice;

    @Schema(description = "购买数量")
    private Integer buyNum;

    @Schema(description = "产品主图")
    private String productImg;


    @Schema(description = "状态")
    private String status;

    @Schema(description = "微信道具id")
    private String productId;


}
