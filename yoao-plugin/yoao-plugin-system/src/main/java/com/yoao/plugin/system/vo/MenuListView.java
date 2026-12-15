package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "Menu list view")
public class MenuListView {

    @Schema(description = "Menu ID", example = "1")
    private Long id;

    @Schema(description = "Parent menu ID", example = "0")
    private Long parentId;

    @Schema(description = "Parent menu name", example = "System Management")
    private String parentName;

    @Schema(description = "Menu code", example = "system_user")
    private String code;

    @Schema(description = "Menu name", example = "User Management")
    private String name;

    @Schema(description = "Menu type", example = "MENU")
    private String menuType;

    @Schema(description = "Route path", example = "/system/user")
    private String routePath;

    @Schema(description = "Component path", example = "system/UserView")
    private String componentPath;

    @Schema(description = "Remote page URL")
    private String remoteUrl;

    @Schema(description = "Remote page opening mode")
    private String remoteTarget;

    @Schema(description = "Icon", example = "user")
    private String icon;

    @Schema(description = "Permission code", example = "system:user:list")
    private String permissionCode;

    @Schema(description = "Visible flag", example = "1")
    private Integer visible;

    @Schema(description = "Sort order", example = "0")
    private Integer sortOrder;

    @Schema(description = "Status", example = "1")
    private Integer status;

    @Schema(description = "Created at")
    private LocalDateTime createTime;
}