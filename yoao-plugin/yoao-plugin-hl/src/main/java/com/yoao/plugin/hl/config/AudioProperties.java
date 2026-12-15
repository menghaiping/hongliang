package com.yoao.plugin.hl.config;

import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.boot.common.RuntimeConfigValues;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 音频解析配置信息
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.audio")
public class AudioProperties implements RuntimeConfigValues {

    /**
     * 音频解析请求地址（中文）
     */
    private static final String DISCERN_URL_KEY = "app.audio.discernUrl";

    /**
     * 音频媒介
     */
    private static final String MODEL_KEY = "app.audio.model";

    /**
     * 音频解析响应格式
     */
    private static final String RESPONSE_FORMAT_KEY = "app.audio.responseFormat";

    /**
     * 签名的key（中文）
     */
    private static final String SIGN_KEY_KEY = "app.audio.signKey";

    /**
     * 音频解析请求地址（日文）
     */
    private static final String JAPANESE_DISCERN_URL_KEY = "app.audio.japaneseDiscernUrl";

    /**
     * 签名的key（日文）
     */
    private static final String JAPANESE_SIGN_KEY_KEY = "app.audio.japaneseSignKey";

    /**
     * 敏感词检测地址
     */
    private static final String SENSITIVE_WORDS_URL = "app.audio.sensitiveWordsUrl";

    /**
     * 敏感词检测签名key
     */
    private static final String SENSITIVE_WORDS_URL_KEY = "app.audio.sensitiveWordsSignKey";

    /**
     * 音频匹配率请求地址
     */
    private static final String AUDIO_MATCH_RATE_URL_KEY = "app.audio.audioMatchRateUrl";

    private final RuntimeConfigStore runtimeConfigStore;

    public AudioProperties(RuntimeConfigStore runtimeConfigStore) {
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

    public String getDiscernUrl() {
        return get(DISCERN_URL_KEY);
    }

    public String getModel() {
        return get(MODEL_KEY);
    }

    public String getResponseFormat() {
        return get(RESPONSE_FORMAT_KEY);
    }

    public String getSignKey() {
        return get(SIGN_KEY_KEY);
    }

    public String getJapaneseDiscernUrl() {
        return get(JAPANESE_DISCERN_URL_KEY);
    }

    public String getJapaneseSignKey() {
        return get(JAPANESE_SIGN_KEY_KEY);
    }

    public String getSensitiveWordsUrl() {
        return get(SENSITIVE_WORDS_URL);
    }

    public String getSensitiveWordsSignKey() {
        return get(SENSITIVE_WORDS_URL_KEY);
    }

    public String getAudioMatchRateUrl() {
        return get(AUDIO_MATCH_RATE_URL_KEY);
    }

    public RuntimeConfigStore getRuntimeConfigStore() {
        return runtimeConfigStore;
    }
}
