package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * resetpassword请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "重置用户密码请求")
public class ResetPasswordRequest extends BaseRequest {

    /**
     * ID。
     */
    @NotNull(message = "用户ID不能为空")
    @IdValue
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /**
     * newpassword。
     */
    @NotBlank
    @Schema(description = "新密码", example = "NewPass123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String newPassword;
}
