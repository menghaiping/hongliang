package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 应用客户端实体。
 */
@Data
@TableName("sys_app_client")
@EqualsAndHashCode(callSuper = true)
public class SystemAppClient extends BaseEntity {

    /**
     * 应用ID。
     */
    @TableField("app_id")
    private String appId;

    /**
     * 编码。
     */
    @TableField("code")
    private String code;

    /**
     * 应用密钥。
     */
    @TableField("app_secret")
    private String appSecret;

    /**
     * 应用名称。
     */
    @TableField("app_name")
    private String appName;

    /**
     * 账号。
     */
    @TableField("account")
    private String account;

    /**
     * 用户编码。
     */
    @TableField("user_code")
    private String userCode;

    /**
     * 客户端类型。
     */
    @TableField("client_type")
    private String clientType;

    /**
     * 状态。
     */
    @TableField("status")
    private Integer status;

    /**
     * 令牌有效期分钟数。
     */
    @TableField("token_ttl_minutes")
    private Long tokenTtlMinutes;

    /**
     * 过期时间。
     */
    @TableField("expire_at")
    private LocalDateTime expireAt;

    /**
     * 备注。
     */
    @TableField("remark")
    private String remark;
}
