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
 * 移动端-专栏详情请求参数
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@Tag(name = "移动端-专栏详情请求参数")
public class GetCustomerOnlineStudyColumnDetailReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "专栏编码不能为空")
    @Schema(description = "专栏编码", required = true)
    private String columnCode;

    @Schema(description = "客户编码", hidden = true)
    private String customerCode;

}
