package com.yoao.boot.cache;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Rediscache服务。
 */
@Service
public class RedisCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisProperties redisProperties;

    public RedisCacheService(RedisTemplate<String, Object> redisTemplate, RedisProperties redisProperties) {
        this.redisTemplate = redisTemplate;
        this.redisProperties = redisProperties;
    }

    /**
     * 写入数据。
     */
    public void put(String module, String key, Object value, Duration ttl) {
        if (value == null && !redisProperties.isCacheNullValues()) {
            return;
        }
        redisTemplate.opsForValue().set(realKey(module, key), value, ttl);
    }

    /**
     * 写入数据。
     */
    public void put(String module, String key, Object value) {
        if (value == null && !redisProperties.isCacheNullValues()) {
            return;
        }
        redisTemplate.opsForValue().set(realKey(module, key), value);
    }

    /**
     * 获取数据。
     */
    public Object get(String module, String key) {
        return redisTemplate.opsForValue().get(realKey(module, key));
    }

    public <T> T get(String module, String key, Class<T> type) {
        Object value = get(module, key);
        if (value == null) {
            return null;
        }
        return type.cast(value);
    }

    /**
     * 删除数据。
     */
    public boolean delete(String module, String key) {
        Boolean deleted = redisTemplate.delete(realKey(module, key));
        return deleted != null && deleted;
    }

    /**
     * 删除batch。
     */
    public long deleteBatch(String module, Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return 0L;
        }
        List<String> realKeys = new java.util.ArrayList<String>();
        for (String key : keys) {
            realKeys.add(realKey(module, key));
        }
        Long count = redisTemplate.delete(realKeys);
        return count == null ? 0L : count;
    }

    /**
     * 处理数据。
     */
    public boolean expire(String module, String key, Duration ttl) {
        Boolean success = redisTemplate.expire(realKey(module, key), ttl);
        return success != null && success;
    }

    public boolean expire( String key, Long seconds) {
        Boolean success = redisTemplate.expire(key, seconds, TimeUnit.SECONDS);
        return success != null && success;
    }
    /**
     * 处理数据。
     */
    public long increment(String module, String key, long delta, Duration ttl) {
        Long value = redisTemplate.opsForValue().increment(realKey(module, key), delta);
        if (ttl != null) {
            redisTemplate.expire(realKey(module, key), ttl.getSeconds(), TimeUnit.SECONDS);
        }
        return value == null ? 0L : value;
    }

    /**
     * 处理get。
     */
    public List<Object> multiGet(String module, Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> realKeys = new java.util.ArrayList<String>();
        for (String key : keys) {
            realKeys.add(realKey(module, key));
        }
        List<Object> values = redisTemplate.opsForValue().multiGet(realKeys);
        return values == null ? Collections.<Object>emptyList() : values;
    }

    /**
     * 按原始key获取数据（不做模块前缀处理）。
     */
    public <T> T getKey(String key, Class<T> type) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return type.cast(value);
    }

    /**
     * 按原始key写入数据（不做模块前缀处理），并设置过期时间。
     *
     * @param key    key
     * @param value  值
     * @param ttl    过期时间（秒）
     * @param type   类型
     */
    public <T> void setKey(String key, T value, long ttl, Class<T> type) {
        redisTemplate.opsForValue().set(key, value, ttl, TimeUnit.SECONDS);
    }

    /**
     * 按原始key写入 int/long 等数值（不做模块前缀处理），并设置过期时间。
     *
     * @param key    key
     * @param value  值
     * @param ttl    过期时间（秒）
     */
    public void setKey(String key, long value, long ttl) {
        redisTemplate.opsForValue().set(key, value, ttl, TimeUnit.SECONDS);
    }


    public void setKey(String key, String value, long ttl) {
        redisTemplate.opsForValue().set(key, value, ttl, TimeUnit.SECONDS);
    }
    /**
     * 按原始key写入数据（不做模块前缀处理），不设置过期时间。
     *
     * @param key    key
     * @param value  值
     * @param type   类型
     */
    public <T> void setKey(String key, T value, Class<T> type) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 按原始key写入 int/long 等数值（不做模块前缀处理），不设置过期时间。
     *
     * @param key    key
     * @param value  值
     */
    public void setKey(String key, long value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 尝试获取分布式锁，使用setIfAbsent实现。
     *
     * @param key     锁的key
     * @param timeout 锁的超时时间（秒）
     * @return true表示获取成功，false表示锁已被占用
     */
    public boolean tryLock(String key, Long timeout) {
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "1", timeout,TimeUnit.SECONDS);
        return Boolean.TRUE.equals(success);
    }

    /**
     * 尝试获取分布式锁，在指定的等待时间内不断重试，直到获取成功或超时。
     *
     * @param key      锁的key
     * @param timeout  锁的超时时间（秒），锁持有超过该时间自动释放
     * @param waitTime 获取锁的最大等待时间（秒），在此时间内不断重试获取锁
     * @return true表示获取成功，false表示在等待时间内未能获取锁
     */
    public boolean tryLock(String key, Long timeout, Long waitTime) {
        long endTime = System.currentTimeMillis() + waitTime * 1000;
        while (System.currentTimeMillis() <= endTime) {
            Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "1", timeout, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(success)) {
                return true;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    /**
     * 释放分布式锁。
     *
     * @param key 锁的key
     */
    public boolean unlock(String key) {
        Boolean deleted = redisTemplate.delete(key);
        return deleted != null && deleted;
    }

    /**
     * 处理键。
     */
    private String realKey(String module, String key) {
        return CacheKeyBuilder.build(redisProperties.getKeyPrefix(), module, key);
    }


    /**
     * 仅当key不存在时写入数据（不做模块前缀处理），不设置过期时间。
     *
     * @param k key
     * @param v 值
     * @return true表示写入成功，false表示key已存在
     */
    public boolean setNX(String k, String v) {
        Boolean success = redisTemplate.opsForValue().setIfAbsent(k, v);
        return Boolean.TRUE.equals(success);
    }
}

