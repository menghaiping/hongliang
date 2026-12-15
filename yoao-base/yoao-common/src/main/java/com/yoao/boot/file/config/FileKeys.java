package com.yoao.boot.file.config;

public final class FileKeys {

    public static final String PLATFORM_TOS = "tos";

    public static final String PLATFORM_MINIO = "minio";

    public static final String KEY_PLATFORM = "file.platform";

    public static final String MINIO = "file.minio.";

    public static final String KEY_MINIO_ENABLED = MINIO + "enabled";

    public static final String KEY_MINIO_ENDPOINT = MINIO + "endpoint";

    public static final String KEY_MINIO_ACCESS_KEY = MINIO + "access-key";

    public static final String KEY_MINIO_SECRET_KEY = MINIO + "secret-key";

    public static final String KEY_MINIO_BUCKET = MINIO + "bucket";

    public static final String KEY_MINIO_DOMAIN = MINIO + "domain";

    public static final String KEY_MINIO_ROOT = MINIO + "root-directory";

    public static final String KEY_MINIO_KEY_PREFIX = MINIO + "key-prefix";

    public static final String TOS = "file.tos.";

    public static final String KEY_TOS_ENABLED = TOS + "enabled";

    public static final String FFMPEG = "file.ffmpeg.";

    public static final String KEY_FFMPEG_CRF = FFMPEG + "crf";

    public static final String KEY_FFMPEG_PRESET = FFMPEG + "preset";

    public static final String KEY_FFMPEG_MAX_WIDTH = FFMPEG + "max-width";

    public static final String KEY_FFMPEG_AUDIO_BITRATE = FFMPEG + "audio-bitrate";

    public static final String KEY_FFMPEG_TIMEOUT_SECONDS = FFMPEG + "timeout-seconds";

    public static final String KEY_TOS_ENDPOINT = TOS + "endpoint";

    public static final String KEY_TOS_REGION = TOS + "region";

    public static final String KEY_TOS_ACCESS_KEY = TOS + "access-key";

    public static final String KEY_TOS_SECRET_KEY = TOS + "secret-key";

    public static final String KEY_TOS_BUCKET = TOS + "bucket";

    public static final String KEY_TOS_DOMAIN = TOS + "domain";

    public static final String KEY_TOS_ROOT = TOS + "root-directory";

    public static final String KEY_TOS_KEY_PREFIX = TOS + "key-prefix";

    private FileKeys() {
    }
}
