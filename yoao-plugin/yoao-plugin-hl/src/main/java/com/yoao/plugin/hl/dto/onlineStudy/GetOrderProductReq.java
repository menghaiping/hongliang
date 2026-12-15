package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:23
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Tag(name = "获取订单产品信息")
public class GetOrderProductReq extends BaseRequest {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description = "订单业务类型，父code:116062913032128888508595")
    private String tradeType;

    @Schema(description = "是否0元订单，父code:1596682955895228010358")
    private String isFree;

    @Schema(description = "购买人code")
    private String buyerCustomerCode;

    @Schema(description = "字典订单产品类型code如线下课程，线上课程")
    private String productType;

    @Schema(description = "产品编码", required = true)
    @NotEmpty
    private List<GetOrderProductDetailReq> productCodes;

}
