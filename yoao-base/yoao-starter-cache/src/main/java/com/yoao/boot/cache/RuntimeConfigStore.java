package com.yoao.boot.cache;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.StringUtils;

/**
 * 基于 Redis 的运行时配置存储。
 * 这里保存的是热刷新后的最终配置值，供多实例统一读取。
 */
public class RuntimeConfigStore {

    /**
     * 运行时配置在 Redis 中使用的模块名。
     */
    public static final String MODULE = "runtime-config";

    /**
     * Redis 访问模板。
     */
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Redis 基础配置。
     */
    private final RedisProperties redisProperties;

    public RuntimeConfigStore(RedisTemplate<String, Object> redisTemplate,
                              RedisProperties redisProperties) {
        this.redisTemplate = redisTemplate;
        this.redisProperties = redisProperties;
    }

    /**
     * 写入一条运行时配置。
     */
    public void put(String key, String value) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        if (value == null) {
            remove(key);
            return;
        }
        redisTemplate.opsForValue().set(realKey(key), value);
    }

    /**
     * 读取一条运行时配置。
     */
    public String get(String key) {
        if (!StringUtils.hasText(key)) {
            return null;
        }
        Object value = redisTemplate.opsForValue().get(realKey(key));
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 删除一条运行时配置。
     */
    public void remove(String key) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        redisTemplate.delete(realKey(key));
    }

    /**
     * 只保留当前仍然有效的配置键。
     */
    public void retainAll(Collection<String> activeKeys) {
        Set<String> normalizedActiveKeys = new LinkedHashSet<String>();
        if (activeKeys != null) {
            for (String key : activeKeys) {
                if (StringUtils.hasText(key)) {
                    normalizedActiveKeys.add(key.trim());
                }
            }
        }
        Set<String> existingKeys = logicalKeys();
        for (String existingKey : existingKeys) {
            if (!normalizedActiveKeys.contains(existingKey)) {
                remove(existingKey);
            }
        }
    }

    /**
     * 返回 Redis 中当前全部运行时配置快照。
     */
    public Map<String, Object> snapshot() {
        Set<String> keys = logicalKeys();
        if (keys.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Object> snapshot = new LinkedHashMap<String, Object>();
        for (String key : keys) {
            snapshot.put(key, get(key));
        }
        return Collections.unmodifiableMap(snapshot);
    }

    /**
     * 扫描 Redis 中当前模块下的所有逻辑 key。
     */
    public Set<String> logicalKeys() {
        Set<String> realKeys = redisTemplate.keys(pattern());
        if (realKeys == null || realKeys.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> logicalKeys = new LinkedHashSet<String>();
        for (String realKey : realKeys) {
            String logicalKey = toLogicalKey(realKey);
            if (logicalKey != null) {
                logicalKeys.add(logicalKey);
            }
        }
        return logicalKeys;
    }

    /**
     * Redis key 扫描模式。
     */
    public String pattern() {
        return CacheKeyBuilder.build(redisProperties.getKeyPrefix(), MODULE, "*");
    }

    /**
     * 构建真实 Redis key。
     */
    public String realKey(String key) {
        return CacheKeyBuilder.build(redisProperties.getKeyPrefix(), MODULE, key);
    }

    /**
     * 将 Redis 中的真实 key 还原成业务侧使用的逻辑 key。
     */
    public String toLogicalKey(String redisKey) {
        String prefix = CacheKeyBuilder.build(redisProperties.getKeyPrefix(), MODULE, "");
        if (!StringUtils.hasText(redisKey) || !redisKey.startsWith(prefix)) {
            return null;
        }
        return redisKey.substring(prefix.length());
    }
}
