package com.yoao.boot.message.service;

import com.yoao.boot.common.RuntimeConfigValues;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class MessageRuntimeConfig {

    private final ObjectProvider<RuntimeConfigValues> runtimeConfigValuesProvider;

    public MessageRuntimeConfig(ObjectProvider<RuntimeConfigValues> runtimeConfigValuesProvider) {
        this.runtimeConfigValuesProvider = runtimeConfigValuesProvider;
    }

    public String getString(String... keys) {
        if (keys == null) {
            return null;
        }
        for (RuntimeConfigValues runtimeConfigValues : getRuntimeConfigValues()) {
            for (String key : keys) {
                if (!StringUtils.hasText(key)) {
                    continue;
                }
                String value = runtimeConfigValues.get(key);
                if (StringUtils.hasText(value)) {
                    return value.trim();
                }
            }
        }
        return null;
    }

    public Boolean getBoolean(String... keys) {
        if (keys == null) {
            return null;
        }
        for (RuntimeConfigValues runtimeConfigValues : getRuntimeConfigValues()) {
            for (String key : keys) {
                if (!StringUtils.hasText(key)) {
                    continue;
                }
                String value = runtimeConfigValues.get(key);
                if (StringUtils.hasText(value)) {
                    return Boolean.valueOf(value.trim());
                }
            }
        }
        return null;
    }

    public Integer getInteger(String... keys) {
        if (keys == null) {
            return null;
        }
        for (RuntimeConfigValues runtimeConfigValues : getRuntimeConfigValues()) {
            for (String key : keys) {
                if (!StringUtils.hasText(key)) {
                    continue;
                }
                Integer value = runtimeConfigValues.getInteger(key);
                if (value != null) {
                    return value;
                }
            }
        }
        return null;
    }

    public Long getLong(String... keys) {
        if (keys == null) {
            return null;
        }
        for (RuntimeConfigValues runtimeConfigValues : getRuntimeConfigValues()) {
            for (String key : keys) {
                if (!StringUtils.hasText(key)) {
                    continue;
                }
                Long value = runtimeConfigValues.getLong(key);
                if (value != null) {
                    return value;
                }
            }
        }
        return null;
    }

    public Map<String, String> getByPrefix(String prefix) {
        if (!StringUtils.hasText(prefix)) {
            return Collections.emptyMap();
        }
        for (RuntimeConfigValues runtimeConfigValues : getRuntimeConfigValues()) {
            Map<String, String> values = runtimeConfigValues.getByPrefix(prefix);
            if (values != null && !values.isEmpty()) {
                return values;
            }
        }
        return Collections.emptyMap();
    }

    public boolean hasPrefix(String prefix) {
        return !getByPrefix(prefix).isEmpty();
    }

    private List<RuntimeConfigValues> getRuntimeConfigValues() {
        List<RuntimeConfigValues> values = runtimeConfigValuesProvider.orderedStream().collect(Collectors.toList());
        return values.isEmpty() ? Collections.<RuntimeConfigValues>emptyList() : values;
    }
}