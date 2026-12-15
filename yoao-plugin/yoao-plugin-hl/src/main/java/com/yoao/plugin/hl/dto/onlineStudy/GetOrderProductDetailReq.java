package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:23
 */
@Data
@Tag(name = "获取订单产品信息--产品编码信息")
public class GetOrderProductDetailReq implements Serializable {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description = "产品编号")
    private String productCode;

    @Schema(description = "购买数量")
    private Integer buyNum;
}
