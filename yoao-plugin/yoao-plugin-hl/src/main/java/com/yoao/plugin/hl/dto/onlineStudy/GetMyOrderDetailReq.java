package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;

/**
 * <p>
 * 移动端-我的订单详情请求参数
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@Tag(name = "移动端-我的订单详情请求参数")
public class GetMyOrderDetailReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单编码", required = true)
    @NotBlank(message = "订单编码不能为空")
    private String orderCode;

    @Schema(description = "客户编码(购买人)", hidden = true)
    private String customerCode;

}
