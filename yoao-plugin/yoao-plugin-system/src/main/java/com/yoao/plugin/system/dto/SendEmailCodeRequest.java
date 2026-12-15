package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发送邮箱验证码请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "发送邮箱验证码请求")
public class SendEmailCodeRequest extends BaseRequest {

    @NotBlank
    @Email
    @Schema(description = "邮箱", example = "user@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;
}
