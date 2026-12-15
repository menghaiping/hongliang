package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录结果视图对象。
 */
@Data
@AllArgsConstructor
@Schema(description = "登录结果")
public class LoginResponse {

    @Schema(description = "访问令牌")
    private String token;

    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType;

    @Schema(description = "过期时长，单位分钟", example = "480")
    private long expiresInMinutes;

    @Schema(description = "请求签名密钥")
    private String secretKey;

    @Schema(description = "刷新令牌")
    private String refresh;

    @Schema(description = "刷新令牌过期时长，单位分钟", example = "10080")
    private long refreshExpiresInMinutes;
}