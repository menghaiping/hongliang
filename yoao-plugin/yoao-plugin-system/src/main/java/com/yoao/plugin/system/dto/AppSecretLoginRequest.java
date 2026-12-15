package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 应用密钥登录请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "应用密钥登录请求")
public class AppSecretLoginRequest extends BaseRequest {

    /**
     * 应用 ID。
     */
    @NotBlank
    @Schema(description = "应用ID", example = "app_demo", requiredMode = Schema.RequiredMode.REQUIRED)
    private String appId;

    /**
     * 应用密钥。
     */
    @NotBlank
    @Schema(description = "应用密钥", example = "3Aad89XyPq12mN7Z", requiredMode = Schema.RequiredMode.REQUIRED)
    private String appSecret;
}
