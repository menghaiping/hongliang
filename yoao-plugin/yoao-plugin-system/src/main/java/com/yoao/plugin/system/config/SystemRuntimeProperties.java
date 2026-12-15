package com.yoao.plugin.system.config;

import com.yoao.boot.cache.RedisProperties;
import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.boot.common.RuntimeConfigValues;
import com.yoao.boot.security.JwtProperties;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 系统端运行时配置读取器。
 * 负责兼容历史配置键，并优先读取 Redis 中的热刷新配置。
 */
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@Component
public class SystemRuntimeProperties implements RuntimeConfigValues {

    /** 历史短信验证码有效期配置键。 */
    private static final String SMS_CODE_TTL_LEGACY_KEY = "app.auth.sms.sms-code-ttl-minutes";

    /** 历史短信验证码有效期兼容配置键。 */
    private static final String SMS_CODE_TTL_LEGACY_COMPAT_KEY = "app.auth.sms-code-ttl-minutes";

    /** 历史短信验证码长度配置键。 */
    private static final String SMS_CODE_LENGTH_LEGACY_KEY = "app.auth.sms.sms-code-length";

    /** 历史短信验证码长度兼容配置键。 */
    private static final String SMS_CODE_LENGTH_LEGACY_COMPAT_KEY = "app.auth.sms-code-length";

    private final long defaultSmsCodeTtlMinutes;

    private final int defaultSmsCodeLength;

    private final long defaultJwtTtlMinutes;

    private final long defaultJwtRefreshTtlMinutes;

    private final long defaultPermissionTtlMinutes;

    private final long defaultDictTtlMinutes;

    private final RuntimeConfigStore runtimeConfigStore;

    public SystemRuntimeProperties(JwtProperties jwtProperties,
                                   RedisProperties redisProperties,
                                   RuntimeConfigStore runtimeConfigStore) {
        this.defaultSmsCodeTtlMinutes = 5L;
        this.defaultSmsCodeLength = 6;
        this.defaultJwtTtlMinutes = jwtProperties.getTtlMinutes() > 0 ? jwtProperties.getTtlMinutes() : 480L;
        this.defaultJwtRefreshTtlMinutes = jwtProperties.getRefreshTtlMinutes() > 0
            ? Math.max(jwtProperties.getRefreshTtlMinutes(), this.defaultJwtTtlMinutes)
            : Math.max(this.defaultJwtTtlMinutes, 10080L);
        this.defaultPermissionTtlMinutes = redisProperties.getPermissionTtlMinutes() > 0 ? redisProperties.getPermissionTtlMinutes() : 60L;
        this.defaultDictTtlMinutes = redisProperties.getDictTtlMinutes() > 0 ? redisProperties.getDictTtlMinutes() : 1440L;
        this.runtimeConfigStore = runtimeConfigStore;
    }

    /**
     * 按配置键读取运行时值，并兼容历史键名。
     */
    @Override
    public String get(String key) {
        if (!StringUtils.hasText(key)) {
            return null;
        }
        String normalizedKey = normalizeKey(key.trim());
        String runtimeValue = runtimeConfigStore.get(normalizedKey);
        if (StringUtils.hasText(runtimeValue)) {
            return runtimeValue.trim();
        }
        return resolveDefaultValue(normalizedKey);
    }

    /**
     * 返回当前全部运行时配置快照。
     */
    @Override
    public Map<String, String> getAll() {
        Map<String, Object> snapshot = runtimeConfigStore.snapshot();
        if (snapshot == null || snapshot.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> values = new LinkedHashMap<String, String>();
        for (Map.Entry<String, Object> entry : snapshot.entrySet()) {
            if (!StringUtils.hasText(entry.getKey())) {
                continue;
            }
            Object rawValue = entry.getValue();
            values.put(entry.getKey(), rawValue == null ? null : String.valueOf(rawValue));
        }
        return values.isEmpty() ? Collections.<String, String>emptyMap() : Collections.unmodifiableMap(values);
    }

    /**
     * 获取短信验证码有效期。
     */
    public long getSmsCodeTtlMinutes() {
        return getLong(KEY_SMS_CODE_TTL_MINUTES, defaultSmsCodeTtlMinutes);
    }

    public void setSmsCodeTtlMinutes(long value) {
        runtimeConfigStore.put(KEY_SMS_CODE_TTL_MINUTES, String.valueOf(value > 0 ? value : defaultSmsCodeTtlMinutes));
    }

    public void resetSmsCodeTtlMinutes() {
        runtimeConfigStore.remove(KEY_SMS_CODE_TTL_MINUTES);
    }

    /**
     * 获取短信验证码长度。
     */
    public int getSmsCodeLength() {
        return getInteger(KEY_SMS_CODE_LENGTH, defaultSmsCodeLength);
    }

    public void setSmsCodeLength(int value) {
        runtimeConfigStore.put(KEY_SMS_CODE_LENGTH, String.valueOf(value > 0 ? value : defaultSmsCodeLength));
    }

    public void resetSmsCodeLength() {
        runtimeConfigStore.remove(KEY_SMS_CODE_LENGTH);
    }

    /**
     * 获取访问令牌有效期。
     */
    public long getJwtTtlMinutes() {
        return getLong(KEY_JWT_TTL_MINUTES, defaultJwtTtlMinutes);
    }

    public void setJwtTtlMinutes(long value) {
        runtimeConfigStore.put(KEY_JWT_TTL_MINUTES, String.valueOf(value > 0 ? value : defaultJwtTtlMinutes));
    }

    public void resetJwtTtlMinutes() {
        runtimeConfigStore.remove(KEY_JWT_TTL_MINUTES);
    }

    /**
     * 获取刷新令牌有效期。
     */
    public long getJwtRefreshTtlMinutes() {
        return Math.max(getLong(KEY_JWT_REFRESH_TTL_MINUTES, defaultJwtRefreshTtlMinutes), getJwtTtlMinutes());
    }

    public void setJwtRefreshTtlMinutes(long value) {
        long actualValue = value > 0 ? value : defaultJwtRefreshTtlMinutes;
        runtimeConfigStore.put(KEY_JWT_REFRESH_TTL_MINUTES, String.valueOf(Math.max(actualValue, getJwtTtlMinutes())));
    }

    public void resetJwtRefreshTtlMinutes() {
        runtimeConfigStore.remove(KEY_JWT_REFRESH_TTL_MINUTES);
    }

    /**
     * 获取权限缓存有效期。
     */
    public long getPermissionTtlMinutes() {
        return getLong(KEY_PERMISSION_TTL_MINUTES, defaultPermissionTtlMinutes);
    }

    public void setPermissionTtlMinutes(long value) {
        runtimeConfigStore.put(KEY_PERMISSION_TTL_MINUTES, String.valueOf(value > 0 ? value : defaultPermissionTtlMinutes));
    }

    public void resetPermissionTtlMinutes() {
        runtimeConfigStore.remove(KEY_PERMISSION_TTL_MINUTES);
    }

    /**
     * 获取字典缓存有效期。
     */
    public long getDictTtlMinutes() {
        return getLong(KEY_DICT_TTL_MINUTES, defaultDictTtlMinutes);
    }

    public void setDictTtlMinutes(long value) {
        runtimeConfigStore.put(KEY_DICT_TTL_MINUTES, String.valueOf(value > 0 ? value : defaultDictTtlMinutes));
    }

    public void resetDictTtlMinutes() {
        runtimeConfigStore.remove(KEY_DICT_TTL_MINUTES);
    }

    /**
     * 兼容历史配置键名，统一映射到当前键。
     */
    private String normalizeKey(String key) {
        if (SMS_CODE_TTL_LEGACY_KEY.equals(key) || SMS_CODE_TTL_LEGACY_COMPAT_KEY.equals(key)) {
            return KEY_SMS_CODE_TTL_MINUTES;
        }
        if (SMS_CODE_LENGTH_LEGACY_KEY.equals(key) || SMS_CODE_LENGTH_LEGACY_COMPAT_KEY.equals(key)) {
            return KEY_SMS_CODE_LENGTH;
        }
        return key;
    }

    /**
     * 读取当前键对应的默认值。
     */
    private String resolveDefaultValue(String key) {
        if (KEY_SMS_CODE_TTL_MINUTES.equals(key)) {
            return String.valueOf(defaultSmsCodeTtlMinutes);
        }
        if (KEY_SMS_CODE_LENGTH.equals(key)) {
            return String.valueOf(defaultSmsCodeLength);
        }
        if (KEY_JWT_TTL_MINUTES.equals(key)) {
            return String.valueOf(defaultJwtTtlMinutes);
        }
        if (KEY_JWT_REFRESH_TTL_MINUTES.equals(key)) {
            return String.valueOf(defaultJwtRefreshTtlMinutes);
        }
        if (KEY_PERMISSION_TTL_MINUTES.equals(key)) {
            return String.valueOf(defaultPermissionTtlMinutes);
        }
        if (KEY_DICT_TTL_MINUTES.equals(key)) {
            return String.valueOf(defaultDictTtlMinutes);
        }
        return null;
    }
}