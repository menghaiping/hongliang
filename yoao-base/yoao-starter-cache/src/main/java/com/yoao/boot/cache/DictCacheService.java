package com.yoao.boot.cache;

import java.time.Duration;

import org.springframework.stereotype.Service;

/**
 * 字典服务。
 */
@Service
public class DictCacheService {

    private static final String MODULE = "dict";

    private final RedisCacheService redisCacheService;
    private final RedisProperties redisProperties;

    public DictCacheService(RedisCacheService redisCacheService, RedisProperties redisProperties) {
        this.redisCacheService = redisCacheService;
        this.redisProperties = redisProperties;
    }

    /**
     * 获取items。
     */
    public Object getItems(String dictCode) {
        return redisCacheService.get(MODULE, dictCode);
    }

    /**
     * 处理items。
     */
    public void cacheItems(String dictCode, Object items, long ttlMinutes) {
        long actualTtlMinutes = ttlMinutes > 0 ? ttlMinutes : redisProperties.getDictTtlMinutes();
        redisCacheService.put(MODULE, dictCode, items, Duration.ofMinutes(actualTtlMinutes));
    }

    /**
     * 清除items。
     */
    public void evictItems(String dictCode) {
        redisCacheService.delete(MODULE, dictCode);
    }
}
