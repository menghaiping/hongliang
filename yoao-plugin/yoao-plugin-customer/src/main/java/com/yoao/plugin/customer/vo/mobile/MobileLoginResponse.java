package com.yoao.plugin.customer.vo.mobile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 移动端登录结果。
 */
@Data
@AllArgsConstructor
@Schema(description = "移动端登录结果")
public class MobileLoginResponse {

    @Schema(description = "访问令牌")
    private String token;

    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType;

    @Schema(description = "过期时长，单位分钟", example = "43200")
    private long expiresInMinutes;

    @Schema(description = "请求签名密钥")
    private String secretKey;

    @Schema(description = "刷新令牌")
    private String refresh;

    @Schema(description = "刷新令牌过期时长，单位分钟", example = "86400")
    private long refreshExpiresInMinutes;

    @Schema(description = "客户信息")
    private MobileCustomerProfileView customer;
}