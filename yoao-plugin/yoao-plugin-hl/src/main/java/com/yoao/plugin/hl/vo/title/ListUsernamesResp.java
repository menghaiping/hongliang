package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @author tdd
 * @data 2026/9/10 17:51
 */
@Schema(description = "根据客户id查信息")
@Data
public class ListUsernamesResp implements Serializable {

    @Schema(description = "用户id")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    /** 用户类型字典值，例如 employee、teacher。 */
    @Schema(description = "user_type")
    private String userType;

    @Schema(description ="code")
    private String code;
    /**
     * 上级用户ID。
     */
    @Schema(description = "上级用户ID")
    private Long superUser;

    /**
     * 用户树节点路径。
     */
    @Schema(description = "用户树节点路径")
    private String treeNode;

    /** The single data role assigned to this user. */
    @Schema(description = "data_role_id")
    private Long dataRoleId;

    @Schema(description = "account")
    private String account;

    @Schema(description = "password_hash")
    private String passwordHash;

    /**
     * 状态：0-禁用，1-启用
     */
    @Schema(description = "status")
    private Integer status;

    @Schema(description = "phone")
    private String phone;

    @Schema(description ="email")
    private String email;

    @Schema(description = "avatar")
    private String avatar;

    @Schema(description ="wechat_qr_code")
    private String wechatQrCode;

    @Schema(description = "token_ttl_minutes")
    private Long tokenTtlMinutes;

    @Schema(description = "auth_source")
    private String authSource;

    @Schema(description = "org_name")
    private String orgName;

    @Schema(description = "visiting_card")
    private String visitingCard;
}
