package com.yoao.plugin.customer.config;

import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.boot.common.RuntimeConfigValues;
import com.yoao.boot.security.JwtProperties;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 移动端运行时配置读取器。
 * Redis 交互能力已经下沉到 yoao-base/starter-cache，这里只保留移动端默认值和读取适配逻辑。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.mobile")
public class MobileRuntimeProperties implements RuntimeConfigValues {

    /**
     * 移动端 JWT 默认有效期（分钟）。
     */
    private long jwtTtlMinutes;

    /**
     * 移动端刷新令牌默认有效期（分钟）。
     */
    private long jwtRefreshTtlMinutes;

    /**
     * 移动端短信验证码默认有效期（分钟）。
     */
    private long smsCodeTtlMinutes = 5;

    /**
     * 移动端短信验证码默认长度。
     */
    private int smsCodeLength = 6;

    /**
     * 移动端权限缓存默认 TTL（分钟）。
     */
    private long permissionTtlMinutes = 60;

    /**
     * 移动端字典缓存默认 TTL（分钟）。
     */
    private long dictTtlMinutes = 1440;

    /**
     * 公共运行时配置存储。
     */
    private final RuntimeConfigStore runtimeConfigStore;

    public MobileRuntimeProperties(RuntimeConfigStore runtimeConfigStore, JwtProperties jwtProperties) {
        this.runtimeConfigStore = runtimeConfigStore;
        this.jwtTtlMinutes = jwtProperties.getTtlMinutes() > 0 ? jwtProperties.getTtlMinutes() : 43200L;
        this.jwtRefreshTtlMinutes = jwtProperties.getRefreshTtlMinutes() > 0
            ? Math.max(jwtProperties.getRefreshTtlMinutes(), this.jwtTtlMinutes)
            : Math.max(this.jwtTtlMinutes, 86400L);
    }

    /**
     * 按配置键读取运行时值。
     * 先从 Redis 热刷新配置读取，缺失时再回退到移动端默认值。
     */
    @Override
    public String get(String key) {
        if (!StringUtils.hasText(key)) {
            return null;
        }
        String normalizedKey = key.trim();
        String runtimeValue = runtimeConfigStore.get(normalizedKey);
        if (StringUtils.hasText(runtimeValue)) {
            return runtimeValue.trim();
        }
        if (KEY_SMS_CODE_TTL_MINUTES.equals(normalizedKey)) {
            return String.valueOf(smsCodeTtlMinutes);
        }
        if (KEY_SMS_CODE_LENGTH.equals(normalizedKey)) {
            return String.valueOf(smsCodeLength);
        }
        if (KEY_JWT_TTL_MINUTES.equals(normalizedKey)) {
            return String.valueOf(jwtTtlMinutes);
        }
        if (KEY_JWT_REFRESH_TTL_MINUTES.equals(normalizedKey)) {
            return String.valueOf(Math.max(jwtRefreshTtlMinutes, jwtTtlMinutes));
        }
        if (KEY_PERMISSION_TTL_MINUTES.equals(normalizedKey)) {
            return String.valueOf(permissionTtlMinutes);
        }
        if (KEY_DICT_TTL_MINUTES.equals(normalizedKey)) {
            return String.valueOf(dictTtlMinutes);
        }
        return null;
    }

    /**
     * 返回 Redis 中当前全部运行时配置快照。
     * 这样消息模板这类前缀型配置也能在移动端被识别到。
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
}