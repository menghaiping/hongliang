package com.yoao.plugin.customer.config;

import com.yoao.boot.cache.RuntimeConfigStore;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Data
@Component
@ConfigurationProperties(prefix = "app.wechat.mini-program")
public class WechatMiniProgramProperties {

    private static final String KEY_APP_ID = "app.wechat.mini-program.app-id";

    private static final String LEGACY_KEY_APP_ID = "app.wechat.mini-program.appId";

    private static final String KEY_APP_SECRET = "app.wechat.mini-program.app-secret";

    private static final String LEGACY_KEY_APP_SECRET = "app.wechat.mini-program.appSecret";

    private static final String KEY_DEFAULT_SOURCE = "app.wechat.mini-program.default-source";

    private static final String LEGACY_KEY_DEFAULT_SOURCE = "app.wechat.mini-program.defaultSource";

    private final RuntimeConfigStore runtimeConfigStore;

    private String appId;

    private String appSecret;

    private String defaultSource = "miniapp";

    public WechatMiniProgramProperties(RuntimeConfigStore runtimeConfigStore) {
        this.runtimeConfigStore = runtimeConfigStore;
    }

    public String getAppId() {
        return getRuntimeValue(KEY_APP_ID, LEGACY_KEY_APP_ID, appId);
    }

    public String getAppSecret() {
        return getRuntimeValue(KEY_APP_SECRET, LEGACY_KEY_APP_SECRET, appSecret);
    }

    public String getDefaultSource() {
        String value = getRuntimeValue(KEY_DEFAULT_SOURCE, LEGACY_KEY_DEFAULT_SOURCE, defaultSource);
        return StringUtils.hasText(value) ? value : defaultSource;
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