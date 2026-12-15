package com.yoao.boot.common;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 运行时配置读取接口。
 * 统一定义常用配置键以及基础类型转换能力。
 */
public interface RuntimeConfigValues {

    /** 短信验证码有效期配置键。 */
    String KEY_SMS_CODE_TTL_MINUTES = "app.message.sms.code.ttl-minutes";

    /** 短信验证码长度配置键。 */
    String KEY_SMS_CODE_LENGTH = "app.message.sms.code.length";

    /** 访问令牌有效期配置键。 */
    String KEY_JWT_TTL_MINUTES = "app.jwt.ttl-minutes";

    /** 刷新令牌有效期配置键。 */
    String KEY_JWT_REFRESH_TTL_MINUTES = "app.jwt.refresh-ttl-minutes";

    /** 权限缓存有效期配置键。 */
    String KEY_PERMISSION_TTL_MINUTES = "app.redis.permission-ttl-minutes";

    /** 字典缓存有效期配置键。 */
    String KEY_DICT_TTL_MINUTES = "app.redis.dict-ttl-minutes";

    /**
     * 按配置键读取原始值。
     */
    String get(String key);

    /**
     * 按字符串读取配置，缺失时返回默认值。
     */
    default String getString(String key, String defaultValue) {
        String value = get(key);
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }

    /**
     * 按 Long 读取配置。
     */
    default Long getLong(String key) {
        String value = get(key);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 按 Long 读取配置，缺失时返回默认值。
     */
    default long getLong(String key, long defaultValue) {
        Long value = getLong(key);
        return value == null ? defaultValue : value;
    }

    /**
     * 按 Integer 读取配置。
     */
    default Integer getInteger(String key) {
        String value = get(key);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 按 Integer 读取配置，缺失时返回默认值。
     */
    default int getInteger(String key, int defaultValue) {
        Integer value = getInteger(key);
        return value == null ? defaultValue : value;
    }

    /**
     * 按 Boolean 读取配置。
     */
    default Boolean getBoolean(String key) {
        String value = get(key);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Boolean.valueOf(value.trim());
    }

    /**
     * 按 Boolean 读取配置，缺失时返回默认值。
     */
    default boolean getBoolean(String key, boolean defaultValue) {
        Boolean value = getBoolean(key);
        return value == null ? defaultValue : value;
    }

    /**
     * 获取当前全部运行时配置。
     */
    default Map<String, String> getAll() {
        return Collections.emptyMap();
    }

    /**
     * 按前缀筛选运行时配置。
     */
    default Map<String, String> getByPrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> all = getAll();
        if (all == null || all.isEmpty()) {
            return Collections.emptyMap();
        }
        String normalizedPrefix = prefix.trim();
        Map<String, String> values = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> entry : all.entrySet()) {
            if (entry.getKey() != null && entry.getKey().startsWith(normalizedPrefix)) {
                values.put(entry.getKey(), entry.getValue());
            }
        }
        return values.isEmpty() ? Collections.<String, String>emptyMap() : Collections.unmodifiableMap(values);
    }
}