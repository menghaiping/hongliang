package com.yoao.plugin.hl.config;

import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.boot.common.RuntimeConfigValues;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 系统端运行时配置读取器。
 * 负责兼容历史配置键，并优先读取 Redis 中的热刷新配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.contract")
public class ContractRoleProperties implements RuntimeConfigValues {

    /**
     * 联系老师对应机构
     */
    private static final String CONTRACT_ROLE_KEY = "app.contract.role";


    private final RuntimeConfigStore runtimeConfigStore;


    public ContractRoleProperties(RuntimeConfigStore runtimeConfigStore) {
        this.runtimeConfigStore = runtimeConfigStore;
    }

    /**
     * 按配置键读取运行时值。
     */
    @Override
    public String get(String key) {
        if (!StringUtils.hasText(key)) {
            return null;
        }
        String runtimeValue = runtimeConfigStore.get(key.trim());
        if (StringUtils.hasText(runtimeValue)) {
            return runtimeValue.trim();
        }
        return "";
    }

    public String getContractRole() {
        return get(CONTRACT_ROLE_KEY);
    }

    public RuntimeConfigStore getRuntimeConfigStore() {
        return runtimeConfigStore;
    }


}