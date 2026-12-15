package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 画像update请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "个人资料更新请求")
public class ProfileUpdateRequest extends BaseRequest {

    /**
     * 用户名。
     */
    @NotBlank
    @Schema(description = "用户名", example = "管理员", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /**
     * 手机号。
     */
    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    /**
     * 邮箱。
     */
    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;

    /**
     * 头像。
     */
    @Schema(description = "头像地址", example = "https://example.com/avatar.png")
    private String avatar;
}
