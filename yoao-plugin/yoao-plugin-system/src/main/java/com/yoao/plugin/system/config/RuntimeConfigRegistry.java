package com.yoao.plugin.system.config;

import com.yoao.boot.cache.RuntimePropertySourceManager;
import java.util.Collections;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Runtime config manager.
 * Writes enabled hot-refresh config items to the runtime property source by their original keys.
 */
@Component
public class RuntimeConfigRegistry {

    private final RuntimePropertySourceManager runtimePropertySourceManager;

    public RuntimeConfigRegistry(RuntimePropertySourceManager runtimePropertySourceManager) {
        this.runtimePropertySourceManager = runtimePropertySourceManager;
    }

    /**
     * Any non-blank config key can be hot-refreshed.
     */
    public boolean supports(String key) {
        return StringUtils.hasText(key);
    }

    /**
     * Refresh a config item into the runtime environment.
     */
    public void refresh(String key, String value) {
        if (!supports(key)) {
            return;
        }
        runtimePropertySourceManager.put(storageKey(key), value);
    }

    /**
     * Remove a config item from the runtime environment.
     */
    public void reset(String key) {
        if (!supports(key)) {
            return;
        }
        runtimePropertySourceManager.remove(storageKey(key));
    }

    /**
     * Runtime configs are stored by their original trimmed keys.
     */
    public String storageKey(String key) {
        return key == null ? null : key.trim();
    }

    /**
     * Hot refresh is generic, so this endpoint exposes a capability marker instead of a whitelist.
     */
    public Map<String, String> supportedKeys() {
        return Collections.singletonMap("*", "any non-blank config key");
    }
}