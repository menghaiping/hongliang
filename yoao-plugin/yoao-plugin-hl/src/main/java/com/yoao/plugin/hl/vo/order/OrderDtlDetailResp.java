package com.yoao.plugin.hl.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * 功能描述
 *
 * @author xl
 * @date 2021/1/27 16:12
 */
@Data
@Tag(name = "下单返回订单明细")
public class OrderDtlDetailResp implements Serializable {

    private static final long serialVersionUID = 8442150058110504812L;

    @Schema(description = "订单明细编号")
    private String orderDtlCode;

    @Schema(description = "产品编号")
    private String productCode;

    @Schema(description = "字典订单产品类型code如线下课程，线上课程")
    private String productType;

    @Schema(description = "购买数量")
    private Integer buyNum;

}
