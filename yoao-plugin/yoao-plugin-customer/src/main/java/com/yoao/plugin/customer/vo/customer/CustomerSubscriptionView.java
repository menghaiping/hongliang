package com.yoao.plugin.customer.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "客户订阅视图")
public class CustomerSubscriptionView {

    @Schema(description = "订阅ID", example = "1")
    private Long id;

    @Schema(description = "订阅编码", example = "subscription_wechat_xxx")
    private String code;

    @Schema(description = "客户编码", example = "customer_001")
    private String customerCode;

    @Schema(description = "客户名称", example = "张三")
    private String customerName;

    @Schema(description = "客户手机号", example = "13800138000")
    private String customerPhone;

    @Schema(description = "提供方", example = "wechat")
    private String provider;

    @Schema(description = "平台", example = "wechat_mini_program")
    private String platform;

    @Schema(description = "来源", example = "miniapp")
    private String source;

    @Schema(description = "appId", example = "wx123")
    private String appId;

    @Schema(description = "openid")
    private String openid;

    @Schema(description = "unionId")
    private String unionId;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatarUrl;

    @Schema(description = "账号标识")
    private String accountNo;

    @Schema(description = "手机号")
    private String phoneNumber;

    @Schema(description = "静默授权时间")
    private LocalDateTime silentAuthorizedAt;

    @Schema(description = "手机号授权时间")
    private LocalDateTime phoneAuthorizedAt;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
