package com.yoao.plugin.hl.dto.order;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:01
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Tag(name = "新增订单通用参数")
public class AddOrderCurrentReq extends BaseRequest {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description = "产品信息", required = true)
    @NotEmpty
    private List<AddOrderProductDetailReq> productDetails;

    @Schema(description = "购买人code", hidden = true)
    private String customerCode;

    @Schema(description = "购买人id", hidden = true)
    private Long buyerCustomerUserId;

    @Schema(description = "订单类型", hidden = true)
    private String tradeType;


}
