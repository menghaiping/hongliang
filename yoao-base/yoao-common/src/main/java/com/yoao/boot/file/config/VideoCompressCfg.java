package com.yoao.boot.file.config;

import lombok.Getter;
import org.springframework.util.StringUtils;

/**
 * 视频压缩（FFmpeg）运行时配置。
 * 从热刷新配置中读取，每次调用都会重新取值。
 * 构造时会对非法值做兜底，回退为内置默认值，保证任何情况下参数可用。
 */
@Getter
public class VideoCompressCfg {

    /** 默认质量参数。 */
    public static final int DEFAULT_CRF = 28;

    /** 默认编码预设。 */
    public static final String DEFAULT_PRESET = "medium";

    /** 默认视频宽度上限。 */
    public static final int DEFAULT_MAX_WIDTH = 720;

    /** 默认音频码率。 */
    public static final String DEFAULT_AUDIO_BITRATE = "128k";

    /** 默认压缩命令执行超时时间（秒）。 */
    public static final int DEFAULT_TIMEOUT_SECONDS = 600;

    /** 质量参数（0-51，数值越大压缩率越高、画质越低，常用 23-28）。 */
    private final int crf;

    /** 编码预设（ultrafast / superfast / veryfast / faster / fast / medium / slow / slower / veryslow）。 */
    private final String preset;

    /** 视频宽度上限，高度按比例自动计算。 */
    private final int maxWidth;

    /** 音频码率，如 128k。 */
    private final String audioBitrate;

    /** 压缩命令执行超时时间（秒）。 */
    private final int timeoutSeconds;

    public VideoCompressCfg(Integer crf, String preset, Integer maxWidth, String audioBitrate,
                            Integer timeoutSeconds) {
        this.crf = sanitizeCrf(crf);
        this.preset = sanitizePreset(preset);
        this.maxWidth = sanitizePositive(maxWidth, DEFAULT_MAX_WIDTH);
        this.audioBitrate = StringUtils.hasText(audioBitrate) ? audioBitrate.trim() : DEFAULT_AUDIO_BITRATE;
        this.timeoutSeconds = sanitizePositive(timeoutSeconds, DEFAULT_TIMEOUT_SECONDS);
    }

    /**
     * 内置默认配置（与 ffmpeg 参考命令一致）。
     */
    public static VideoCompressCfg defaults() {
        return new VideoCompressCfg(null, null, null, null, null);
    }

    private static int sanitizeCrf(Integer crf) {
        if (crf == null || crf < 0 || crf > 51) {
            return DEFAULT_CRF;
        }
        return crf;
    }

    private static String sanitizePreset(String preset) {
        if (!StringUtils.hasText(preset)) {
            return DEFAULT_PRESET;
        }
        return preset.trim().toLowerCase();
    }

    private static int sanitizePositive(Integer value, int defaultValue) {
        if (value == null || value <= 0) {
            return defaultValue;
        }
        return value;
    }
}
