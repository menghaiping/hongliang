package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * changepassword请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "修改个人密码请求")
public class ChangePasswordRequest extends BaseRequest {

    /**
     * oldpassword。
     */
    @NotBlank
    @Schema(description = "旧密码", example = "OldPass123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String oldPassword;

    /**
     * newpassword。
     */
    @NotBlank
    @Schema(description = "新密码", example = "NewPass123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String newPassword;
}
