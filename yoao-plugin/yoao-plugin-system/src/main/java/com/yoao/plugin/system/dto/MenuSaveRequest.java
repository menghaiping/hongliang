package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Menu save request")
public class MenuSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "Menu ID", example = "1")
    private Long id;

    @Schema(description = "Parent menu ID", example = "0", defaultValue = "0")
    private Long parentId = 0L;

    @NotBlank
    @Schema(description = "Menu name", example = "System", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank
    @Schema(description = "Menu type", example = "MENU", requiredMode = Schema.RequiredMode.REQUIRED)
    private String menuType;

    @Schema(description = "Route path", example = "/system/user")
    private String routePath;

    @Schema(description = "Component path", example = "system/UserView")
    private String componentPath;

    @Schema(description = "Remote page URL for report or external system", example = "https://reports.example.com/dashboard")
    private String remoteUrl;

    @Schema(description = "Remote page opening mode: iframe or blank", example = "iframe", defaultValue = "iframe")
    private String remoteTarget = "iframe";

    @Schema(description = "Icon", example = "Users")
    private String icon;

    @Schema(description = "Permission code", example = "system:user:list")
    private String permissionCode;

    @FlagValue
    @Schema(description = "Visible", example = "1", defaultValue = "1")
    private Integer visible = 1;

    @Schema(description = "Sort order", example = "0", defaultValue = "0")
    private Integer sortOrder = 0;

    @FlagValue
    @Schema(description = "Status", example = "1", defaultValue = "1")
    private Integer status = 1;
}