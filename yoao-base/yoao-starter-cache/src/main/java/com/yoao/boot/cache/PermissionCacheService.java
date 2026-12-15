package com.yoao.boot.cache;

import com.yoao.boot.common.RuntimeConfigValues;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class PermissionCacheService {

    private static final String MODULE = "permission";

    private final RedisCacheService redisCacheService;
    private final RedisProperties redisProperties;
    private final ObjectProvider<RuntimeConfigValues> runtimeConfigValuesProvider;

    public PermissionCacheService(RedisCacheService redisCacheService,
                                  RedisProperties redisProperties,
                                  ObjectProvider<RuntimeConfigValues> runtimeConfigValuesProvider) {
        this.redisCacheService = redisCacheService;
        this.redisProperties = redisProperties;
        this.runtimeConfigValuesProvider = runtimeConfigValuesProvider;
    }

    @SuppressWarnings("unchecked")
    public List<String> getUserPermissions(Long userId) {
        return (List<String>) redisCacheService.get(MODULE, String.valueOf(userId));
    }

    public void cacheUserPermissions(Long userId, List<String> permissions) {
        redisCacheService.put(MODULE, String.valueOf(userId), permissions,
            Duration.ofMinutes(resolvePermissionTtlMinutes()));
    }

    public void evictUserPermissions(Long userId) {
        redisCacheService.delete(MODULE, String.valueOf(userId));
    }

    private long resolvePermissionTtlMinutes() {
        for (RuntimeConfigValues runtimeConfigValues : runtimeConfigValuesProvider.orderedStream().collect(Collectors.toList())) {
            Long value = runtimeConfigValues.getLong(RuntimeConfigValues.KEY_PERMISSION_TTL_MINUTES);
            if (value != null) {
                return value.longValue();
            }
        }
        return redisProperties.getPermissionTtlMinutes();
    }
}