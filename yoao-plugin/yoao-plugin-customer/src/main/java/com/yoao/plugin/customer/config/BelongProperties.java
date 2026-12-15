package com.yoao.plugin.customer.config;

import com.yoao.boot.cache.RuntimeConfigStore;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * @Auther: admin
 * @Date: 2026/7/23 16:46
 * @Description: BelongProperties
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.belong")
public class BelongProperties {

    private static final String DEFAULT_BELONG_CODE = "app.belong.defaultBelongCode";

    /** 默认归属编码（未配置时的兜底值：平台管理员） */
    private static final String FALLBACK_DEFAULT_BELONG_CODE = "admin-platform";

    /** 默认根组织编码（宏亮/平台） */
    private static final String FALLBACK_ROOT_ORG_CODE = "234567";

    private final RuntimeConfigStore runtimeConfigStore;

    /**
     * 默认归属编码
     */
    private String defaultBelongCode;

    /**
     * 默认归属类型（归属线层级 roleCode），未配置时自动从归属线配置查询。
     */
    private String defaultBelongRoleCode;


    public BelongProperties(RuntimeConfigStore runtimeConfigStore) {
        this.runtimeConfigStore = runtimeConfigStore;
    }

    /**
     * 获取默认归属员工编码，优先使用配置文件值，回退到平台管理员。
     */
    public String getDefaultBelongCode() {
        if (StringUtils.hasText(defaultBelongCode)) {
            return defaultBelongCode.trim();
        }
        // 尝试从运行时配置读取
        String runtimeValue = runtimeConfigStore.get(DEFAULT_BELONG_CODE);
        if (StringUtils.hasText(runtimeValue)) {
            return runtimeValue.trim();
        }
        return FALLBACK_DEFAULT_BELONG_CODE;
    }

    /**
     * 获取默认根组织编码（当归属员工无法查到机构时的兜底值）。
     */
    public String getDefaultOrgCode() {
        return FALLBACK_ROOT_ORG_CODE;
    }
    
    /**
     * 获取默认归属类型（roleCode）。优先使用配置文件值，未配置时返回 null（由调用方通过归属线配置动态查询）。
     */
    public String getDefaultBelongRoleCode() {
        if (StringUtils.hasText(defaultBelongRoleCode)) {
            return defaultBelongRoleCode.trim();
        }
        return null;
    }

    private String getRuntimeValue(String key, String legacyKey, String defaultValue) {
        String value = runtimeConfigStore.get(key);
        if (StringUtils.hasText(value)) {
            return value.trim();
        }
        value = runtimeConfigStore.get(legacyKey);
        if (StringUtils.hasText(value)) {
            return value.trim();
        }
        return defaultValue;
    }
}
