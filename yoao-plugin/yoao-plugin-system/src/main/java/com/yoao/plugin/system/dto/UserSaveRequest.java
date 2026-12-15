package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdListValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "User save request")
public class UserSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "User ID", example = "1")
    private Long id;
    @IdValue
    @Schema(description = "上级用户ID", example = "1")
    private Long superUser;

    @IdValue
//    @NotNull
    @Schema(description = "数据角色ID")
    private Long dataRoleId;

    @NotBlank
    @Schema(description = "Username", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

//    @NotBlank
    @Schema(description = "用户类型", example = "employee", requiredMode = Schema.RequiredMode.REQUIRED)
    private String userType;

    @NotBlank
    @Schema(description = "Account", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String account;


    @Schema(description = "Password", example = "Admin123")
    private String password;

//    @NotEmpty
    @IdListValue
    @Schema(description = "Organization ID list", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> orgIds;

    @IdListValue
    @Schema(description = "Position IDs")
    private List<Long> postIds;

    @FlagValue
    @Schema(description = "Status", example = "1", defaultValue = "1")
    private Integer status = 1;

    @Schema(description = "Phone", example = "13800138000")
    private String phone;

    @Schema(description = "Email", example = "admin@example.com")
    private String email;

    @Schema(description = "Avatar URL", example = "https://example.com/avatar.png")
    private String avatar;

    @Schema(description = "Wechat QR code URL", example = "https://example.com/wechat-qr.png")
    private String wechatQrCode;

    @Min(value = 0, message = "Token ttl minutes must not be negative")
    @Schema(description = "Token ttl minutes", example = "120")
    private Long tokenTtlMinutes;

    @IdListValue
    @Schema(description = "Role IDs")
    private List<Long> roleIds;
}
