package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
@Schema(description = "User view")
public class UserView {

    @Schema(description = "User ID", example = "1")
    private Long id;

    @Schema(description = "User code", example = "100000000000000001")
    private String code;
    @Schema(description = "上级用户ID", example = "1")
    private Long superUser;

    @Schema(description = "上级用户名称", example = "System Admin")
    private String superUserName;

    @Schema(description = "用户树节点路径")
    private String treeNode;

    @Schema(description = "数据角色ID")
    private Long dataRoleId;

    @Schema(description = "数据角色名称")
    private String dataRoleName;

    @Schema(description = "Username", example = "System Admin")
    private String username;

    @Schema(description = "用户类型")
    private String userType;

    @Schema(description = "Account", example = "admin")
    private String account;


    @Schema(description = "Primary organization ID", example = "1")
    private Long orgId;

    @Schema(description = "Primary organization name", example = "Root Organization")
    private String orgName;

    @Schema(description = "Organization ID list")
    private List<Long> orgIds;

    @Schema(description = "Organization name list")
    private List<String> orgNames;

    @Schema(description = "Position ID list")
    private List<Long> postIds;

    @Schema(description = "Position name list")
    private List<String> postNames;

    @Schema(description = "Status", example = "1")
    private Integer status;

    @Schema(description = "Phone", example = "13800138000")
    private String phone;

    @Schema(description = "Email", example = "admin@example.com")
    private String email;

    @Schema(description = "Avatar URL", example = "https://example.com/avatar.png")
    private String avatar;

    @Schema(description = "Wechat QR code URL", example = "https://example.com/wechat-qr.png")
    private String wechatQrCode;

    @Schema(description = "Token ttl minutes", example = "120")
    private Long tokenTtlMinutes;

    @Schema(description = "Created at")
    private LocalDateTime createTime;

    @Schema(description = "Role ID list")
    private List<Long> roleIds;

    @Schema(description = "Role name list")
    private List<String> roleNames;
}
