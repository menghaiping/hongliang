package com.yoao.boot.cache;

import java.util.Map;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;

/**
 * 运行时属性源管理器。
 * 将 Redis 中的热刷新配置挂到 Spring Environment 的最高优先级属性源中。
 */
public class RuntimePropertySourceManager {

    /**
     * 注入到 Spring Environment 中的属性源名称。
     */
    public static final String SOURCE_NAME = "runtimeConfigItemPropertySource";

    /**
     * 底层 Redis 运行时配置存储。
     */
    private final RuntimeConfigStore runtimeConfigStore;

    public RuntimePropertySourceManager(ConfigurableEnvironment environment,
                                        RuntimeConfigStore runtimeConfigStore) {
        this.runtimeConfigStore = runtimeConfigStore;
        PropertySource<RuntimeConfigStore> propertySource = new PropertySource<RuntimeConfigStore>(SOURCE_NAME, runtimeConfigStore) {
            @Override
            public Object getProperty(String name) {
                return source.get(name);
            }
        };
        if (environment.getPropertySources().contains(SOURCE_NAME)) {
            environment.getPropertySources().replace(SOURCE_NAME, propertySource);
        } else {
            environment.getPropertySources().addFirst(propertySource);
        }
    }

    /**
     * 写入一条运行时属性。
     */
    public void put(String key, String value) {
        runtimeConfigStore.put(key, value);
    }

    /**
     * 删除一条运行时属性。
     */
    public void remove(String key) {
        runtimeConfigStore.remove(key);
    }

    /**
     * 返回当前运行时属性快照。
     */
    public Map<String, Object> snapshot() {
        return runtimeConfigStore.snapshot();
    }
}
