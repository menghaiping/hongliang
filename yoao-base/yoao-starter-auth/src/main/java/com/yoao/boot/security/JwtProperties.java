package com.yoao.boot.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    /**
     * JWT 签名密钥。
     */
    private String secret;

    /**
     * 访问令牌有效期，单位分钟。
     */
    private long ttlMinutes;

    /**
     * 刷新令牌有效期，单位分钟。
     */
    private long refreshTtlMinutes;
}