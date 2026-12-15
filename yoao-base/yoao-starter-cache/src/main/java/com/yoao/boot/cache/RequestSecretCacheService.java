package com.yoao.boot.cache;

import java.time.Duration;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * requestsecretcache服务。
 */
@Service
public class RequestSecretCacheService {

    private static final String MODULE = "request-secret";

    private final RedisCacheService redisCacheService;
    private final RedisProperties redisProperties;

    public RequestSecretCacheService(RedisCacheService redisCacheService, RedisProperties redisProperties) {
        this.redisCacheService = redisCacheService;
        this.redisProperties = redisProperties;
    }

    /**
     * 处理键。
     */
    public String issueSecretKey(String token, long ttlMinutes) {
        String secretKey = UUID.randomUUID().toString().replace("-", "");
        long actualTtlMinutes = ttlMinutes > 0 ? ttlMinutes : redisProperties.getTokenTtlMinutes();
        redisCacheService.put(MODULE, token, secretKey, Duration.ofMinutes(actualTtlMinutes));
        return secretKey;
    }

    /**
     * 获取键。
     */
    public String getSecretKey(String token) {
        return redisCacheService.get(MODULE, token, String.class);
    }

    /**
     * 清除键。
     */
    public void evictSecretKey(String token) {
        redisCacheService.delete(MODULE, token);
    }
}
