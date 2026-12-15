package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 刷新令牌请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "刷新令牌请求")
public class RefreshTokenRequest extends BaseRequest {

    /**
     * 刷新令牌。
     */
    @NotBlank
    @Schema(description = "刷新令牌", requiredMode = Schema.RequiredMode.REQUIRED)
    private String refresh;
}