package com.yoao.boot.cache;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Redis配置属性。
 */
@Data
@ConfigurationProperties(prefix = "app.redis")
public class RedisProperties {

    /**
     * 键前缀。
     */
    private String keyPrefix = "yoao";
    /**
     * 令牌有效期分钟数。
     */
    private long tokenTtlMinutes = 480;
    /**
     * TTL分钟数。
     */
    private long permissionTtlMinutes = 60;
    /**
     * 字典TTL分钟数。
     */
    private long dictTtlMinutes = 1440;
    /**
     * 配置TTL分钟数。
     */
    private long configTtlMinutes = 30;
    /**
     * cachenullvalues。
     */
    private boolean cacheNullValues = false;
}
