package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

@Data
@Schema(description = "Current logged-in user information")
public class CurrentUserResponse {

    @Schema(description = "User ID", example = "1")
    private Long userId;

    @Schema(description = "User code", example = "U001")
    private String userCode;

    @Schema(description = "Username", example = "System Admin")
    private String username;

    @Schema(description = "Account", example = "admin")
    private String account;

    @Schema(description = "Primary organization ID", example = "1")
    private Long orgId;

    @Schema(description = "Primary organization name", example = "Headquarters")
    private String orgName;

    @Schema(description = "Organization ID list")
    private List<Long> orgIds;

    @Schema(description = "Organization name list")
    private List<String> orgNames;

    @Schema(description = "Role code list")
    private List<String> roleCodes;

    @Schema(description = "Role name list")
    private List<String> roleNames;

    @Schema(description = "Permission code list")
    private List<String> permissions;

    @Schema(description = "Menu tree")
    private List<MenuTreeNode> menus;
}