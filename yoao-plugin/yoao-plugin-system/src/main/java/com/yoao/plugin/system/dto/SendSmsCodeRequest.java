package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * send短信验证码请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "发送短信验证码请求")
public class SendSmsCodeRequest extends BaseRequest {

    /**
     * 手机号。
     */
    @NotBlank
    @Schema(description = "手机号", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;
}
