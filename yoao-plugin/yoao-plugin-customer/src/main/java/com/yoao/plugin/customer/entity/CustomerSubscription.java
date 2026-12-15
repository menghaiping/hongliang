package com.yoao.plugin.customer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("crm_customer_subscription")
@EqualsAndHashCode(callSuper = true)
public class CustomerSubscription extends BaseEntity {

    @TableField("code")
    private String code;

    @TableField("customer_code")
    private String customerCode;

    @TableField("provider")
    private String provider;

    @TableField("platform")
    private String platform;

    @TableField("source")
    private String source;

    @TableField("app_id")
    private String appId;

    @TableField("openid")
    private String openid;

    @TableField("union_id")
    private String unionId;

    @TableField("nickname")
    private String nickname;

    @TableField("avatar_url")
    private String avatarUrl;

    @TableField("account_no")
    private String accountNo;

    @TableField("phone_number")
    private String phoneNumber;

    @TableField("silent_authorized_at")
    private LocalDateTime silentAuthorizedAt;

    @TableField("phone_authorized_at")
    private LocalDateTime phoneAuthorizedAt;

    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;
}
