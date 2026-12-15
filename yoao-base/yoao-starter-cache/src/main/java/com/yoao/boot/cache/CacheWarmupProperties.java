package com.yoao.boot.cache;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 缓存预热配置。
 */
@Data
@ConfigurationProperties(prefix = "app.cache.warmup")
public class CacheWarmupProperties {

    /**
     * 是否启用启动缓存预热。
     */
    private boolean enabled = true;

    /**
     * 核心线程数。
     */
    private int corePoolSize = 2;

    /**
     * 最大线程数。
     */
    private int maxPoolSize = 4;

    /**
     * 队列容量。
     */
    private int queueCapacity = 64;

    /**
     * 空闲线程保活秒数。
     */
    private int keepAliveSeconds = 60;

    /**
     * 预热线程名前缀。
     */
    private String threadNamePrefix = "cache-warmup-";
}