package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.security.AuthUserInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_user")
@EqualsAndHashCode(callSuper = true)
public class SystemUser extends BaseEntity implements AuthUserInfo {

    @TableField("username")
    private String username;

    /** 用户类型字典值，例如 employee、teacher。 */
    @TableField("user_type")
    private String userType;

    @TableField("code")
    private String code;
    /**
     * 上级用户ID。
     */
    @TableField("super_user")
    private Long superUser;

    /**
     * 用户树节点路径。
     */
    @TableField("tree_node")
    private String treeNode;

    /** The single data role assigned to this user. */
    @TableField("data_role_id")
    private Long dataRoleId;

    @TableField("account")
    private String account;

    @TableField("password_hash")
    private String passwordHash;

    /**
     * 状态：0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    @TableField("phone")
    private String phone;

    @TableField("email")
    private String email;

    @TableField("avatar")
    private String avatar;

    @TableField("wechat_qr_code")
    private String wechatQrCode;

    @TableField("token_ttl_minutes")
    private Long tokenTtlMinutes;

    @TableField(exist = false)
    private String authSource;

    @TableField(exist = false)
    private String orgName;

    @TableField("visiting_card")
    private String visitingCard;
}
