package com.yoao.boot.file.config;

import com.yoao.boot.common.RuntimeConfigValues;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class FileCfg {

    private static final String DEFAULT_PLATFORM = FileKeys.PLATFORM_MINIO;

    private final ObjectProvider<RuntimeConfigValues> valuesProvider;

    public FileCfg(ObjectProvider<RuntimeConfigValues> valuesProvider) {
        this.valuesProvider = valuesProvider;
    }

    public String platform() {
        String value = str(FileKeys.KEY_PLATFORM);
        if (!StringUtils.hasText(value)) {
            return DEFAULT_PLATFORM;
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    public MinioCfg minio() {
        return new MinioCfg(
            bool(false, FileKeys.KEY_MINIO_ENABLED),
            str(FileKeys.KEY_MINIO_ENDPOINT),
            str(FileKeys.KEY_MINIO_ACCESS_KEY),
            str(FileKeys.KEY_MINIO_SECRET_KEY),
            str(FileKeys.KEY_MINIO_BUCKET),
            str(FileKeys.KEY_MINIO_DOMAIN),
            str(FileKeys.KEY_MINIO_ROOT),
            str(FileKeys.KEY_MINIO_KEY_PREFIX)
        );
    }

    public TosCfg tos() {
        return new TosCfg(
            bool(false, FileKeys.KEY_TOS_ENABLED),
            str(FileKeys.KEY_TOS_ENDPOINT),
            str(FileKeys.KEY_TOS_REGION),
            str(FileKeys.KEY_TOS_ACCESS_KEY),
            str(FileKeys.KEY_TOS_SECRET_KEY),
            str(FileKeys.KEY_TOS_BUCKET),
            str(FileKeys.KEY_TOS_DOMAIN),
            str(FileKeys.KEY_TOS_ROOT),
            str(FileKeys.KEY_TOS_KEY_PREFIX)
        );
    }

    /**
     * 读取视频压缩（FFmpeg）配置，每次调用都会从运行时配置重新取值，支持热刷新。
     * 非法/缺失的值由 {@link VideoCompressCfg} 构造时兜底为内置默认值。
     */
    public VideoCompressCfg videoCompress() {
        return new VideoCompressCfg(
            parseInteger(str(FileKeys.KEY_FFMPEG_CRF)),
            str(FileKeys.KEY_FFMPEG_PRESET),
            parseInteger(str(FileKeys.KEY_FFMPEG_MAX_WIDTH)),
            str(FileKeys.KEY_FFMPEG_AUDIO_BITRATE),
            parseInteger(str(FileKeys.KEY_FFMPEG_TIMEOUT_SECONDS))
        );
    }

    private Integer parseInteger(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean bool(boolean defaultValue, String... keys) {
        for (RuntimeConfigValues values : values()) {
            for (String key : keys) {
                if (!StringUtils.hasText(key)) {
                    continue;
                }
                Boolean value = values.getBoolean(key);
                if (value != null) {
                    return value.booleanValue();
                }
            }
        }
        return defaultValue;
    }

    private String str(String... keys) {
        if (keys == null) {
            return null;
        }
        for (RuntimeConfigValues values : values()) {
            for (String key : keys) {
                if (!StringUtils.hasText(key)) {
                    continue;
                }
                String value = values.get(key);
                if (StringUtils.hasText(value)) {
                    return value.trim();
                }
            }
        }
        return null;
    }

    private List<RuntimeConfigValues> values() {
        return valuesProvider.orderedStream().collect(Collectors.toList());
    }

    public static String applyPrefix(String key, String keyPrefix) {
        if (!StringUtils.hasText(keyPrefix)) {
            return key;
        }
        String prefix = trim(keyPrefix);
        if (!StringUtils.hasText(prefix)) {
            return key;
        }
        if (key.startsWith(prefix + "/") || key.equals(prefix)) {
            return key;
        }
        return prefix + "/" + key;
    }

    public static String url(String base, String key) {
        return url(base, null, key);
    }

    public static String url(String base, String rootDirectory, String key) {
        String result = join(base, rootDirectory);
        return join(result, key);
    }

    public static String trim(String value) {
        String result = value == null ? "" : value.trim();
        while (result.startsWith("/")) {
            result = result.substring(1);
        }
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static String join(String base, String path) {
        if (!StringUtils.hasText(path)) {
            return base;
        }
        String normalizedPath = trim(path);
        if (!StringUtils.hasText(normalizedPath)) {
            return base;
        }
        if (base.endsWith("/")) {
            return base + normalizedPath;
        }
        return base + "/" + normalizedPath;
    }
}



