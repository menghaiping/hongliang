package com.yoao.boot.file.config;

import org.springframework.util.StringUtils;

public final class TosCfg {

    private final boolean enabled;

    private final String endpoint;

    private final String region;

    private final String accessKey;

    private final String secretKey;

    private final String bucket;

    private final String domain;

    private final String rootDirectory;

    private final String keyPrefix;

    TosCfg(boolean enabled,
           String endpoint,
           String region,
           String accessKey,
           String secretKey,
           String bucket,
           String domain,
           String rootDirectory,
           String keyPrefix) {
        this.enabled = enabled;
        this.endpoint = endpoint;
        this.region = region;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        this.bucket = bucket;
        this.domain = domain;
        this.rootDirectory = rootDirectory;
        this.keyPrefix = keyPrefix;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isReady() {
        return StringUtils.hasText(endpoint)
            && StringUtils.hasText(region)
            && StringUtils.hasText(accessKey)
            && StringUtils.hasText(secretKey)
            && StringUtils.hasText(bucket);
    }

    public String clientSign() {
        return String.valueOf(enabled) + "|"
            + String.valueOf(endpoint) + "|"
            + String.valueOf(region) + "|"
            + String.valueOf(accessKey) + "|"
            + String.valueOf(secretKey) + "|"
            + String.valueOf(bucket);
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getRegion() {
        return region;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public String getBucket() {
        return bucket;
    }

    public String getDomain() {
        return domain;
    }

    public String getRootDirectory() {
        return rootDirectory;
    }

    public String getKeyPrefix() {
        return keyPrefix;
    }
}
