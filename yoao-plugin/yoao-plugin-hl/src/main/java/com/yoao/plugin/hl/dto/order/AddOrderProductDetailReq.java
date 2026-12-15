package com.yoao.plugin.hl.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:01
 */
@Data
@Tag(name = "新增订单--产品信息--产品编码信息")
public class AddOrderProductDetailReq implements Serializable {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description = "产品编号", required = true)
    private String productCode;

    @Schema(description = "购买数量", required = true)
    private Integer buyNum;


}
