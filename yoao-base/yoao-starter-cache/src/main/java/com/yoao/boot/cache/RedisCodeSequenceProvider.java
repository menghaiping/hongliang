package com.yoao.boot.cache;

import com.yoao.boot.code.CodeSequenceProvider;
import com.yoao.boot.code.CodeSequenceProviders;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.Duration;

/**
 * @Auther: admin
 * @Date: 2026/7/24 09:29
 * @Description: RedisCodeSequenceProvider
 */
@Component
public class RedisCodeSequenceProvider implements CodeSequenceProvider {

    private final RedisCacheService redisCacheService;

    public RedisCodeSequenceProvider(RedisCacheService redisCacheService) {
        this.redisCacheService = redisCacheService;
    }

    @PostConstruct
    public void init() {
        CodeSequenceProviders.setProvider(this);
    }

    @Override
    public long next(String module, String key, Duration ttl) {
        return redisCacheService.increment(module, key, 1L, ttl);
    }
}