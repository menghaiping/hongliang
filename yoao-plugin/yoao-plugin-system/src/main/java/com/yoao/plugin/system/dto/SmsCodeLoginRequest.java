package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 短信验证码请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "短信验证码登录请求")
public class SmsCodeLoginRequest extends BaseRequest {

    /**
     * 手机号。
     */
    @NotBlank
    @Schema(description = "手机号", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;

    /**
     * 编码。
     */
    @NotBlank
    @Schema(description = "验证码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
}
