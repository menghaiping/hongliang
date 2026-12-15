package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Account login request")
public class LoginRequest extends BaseRequest {

    @NotBlank
    @Schema(description = "Account", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String account;

    @NotBlank
    @Schema(description = "Password", example = "Admin123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "图形验证码标识，启用图形验证码时必填")
    private String captchaId;

    @Schema(description = "图形验证码，启用图形验证码时必填")
    private String captchaCode;
}