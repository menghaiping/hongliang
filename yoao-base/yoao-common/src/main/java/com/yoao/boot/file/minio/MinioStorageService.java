package com.yoao.boot.file.minio;

import com.yoao.boot.common.SnowflakeIdGenerator;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.file.config.ContentTypeResolver;
import com.yoao.boot.file.config.FileCfg;
import com.yoao.boot.file.config.MinioCfg;
import io.minio.MinioClient;
import io.minio.ObjectWriteResponse;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MinioStorageService {

    private final SnowflakeIdGenerator snowflakeIdGenerator;

    private final FileCfg fileCfg;

    private final Object clientMonitor = new Object();

    private volatile CachedClient cachedClient;

    public MinioStorageService(SnowflakeIdGenerator snowflakeIdGenerator, FileCfg fileCfg) {
        this.snowflakeIdGenerator = snowflakeIdGenerator;
        this.fileCfg = fileCfg;
    }

    public boolean isEnabled() {
        return resolveConfig().isEnabled();
    }

    public String getBucket() {
        return resolveConfig().getBucket();
    }

    public MinioUploadResult upload(String key, byte[] content) {
        return upload(key, content, null);
    }

    public MinioUploadResult upload(String key, InputStream inputStream) {
        try {
            return upload(key, StreamUtils.copyToByteArray(inputStream));
        } catch (IOException e) {
            throw new BizException("error.storage.minio.read-upload-stream-failed");
        }
    }

    public MinioUploadResult upload(String key, MultipartFile file) {
        try {
            return upload(key, file.getBytes(), file.getContentType());
        } catch (IOException e) {
            throw new BizException("error.storage.minio.read-upload-file-failed");
        }
    }

    public MinioUploadResult uploadAutoKey(@Nullable String directory, MultipartFile file) {
        String extension = extractExtension(file.getOriginalFilename());
        String key = buildKey(directory, snowflakeIdGenerator.nextId() + extension);
        return upload(key, file);
    }

    public void delete(String key) {
        MinioCfg config = requireReadyConfig();
        MinioClient minioClient = getOrCreateClient(config);
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                .bucket(config.getBucket())
                .object(normalizeKey(key, config))
                .build());
        } catch (Exception e) {
            throw new BizException("error.storage.minio.delete-failed:" + e.getMessage());
        }
    }

    public String buildKey(@Nullable String directory, String fileName) {
        return buildKey(directory, fileName, resolveConfig());
    }

    public String getObjectUrl(String key) {
        return getObjectUrl(key, resolveConfig());
    }

    private MinioUploadResult upload(String key, byte[] content, @Nullable String contentType) {
        MinioCfg config = requireReadyConfig();
        MinioClient minioClient = getOrCreateClient(config);
        String normalizedKey = normalizeKey(key, config);
        try (InputStream inputStream = new ByteArrayInputStream(content)) {
            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                .bucket(config.getBucket())
                .object(normalizedKey)
                .stream(inputStream, content.length, -1);
            String resolved = ContentTypeResolver.resolve(contentType, key);
            if (StringUtils.hasText(resolved)) {
                builder.contentType(resolved);
            }
            // 保证浏览器在线预览，而不是当成附件下载
            builder.extraHeaders(Collections.singletonMap(
                    "Content-Disposition", ContentTypeResolver.CONTENT_DISPOSITION_INLINE));
            ObjectWriteResponse response = minioClient.putObject(builder.build());
            return new MinioUploadResult(
                config.getBucket(),
                normalizedKey,
                response == null ? null : response.etag(),
                getObjectUrl(normalizedKey, config)
            );
        } catch (Exception e) {
            throw new BizException("error.storage.minio.upload-failed:" + e.getMessage());
        }
    }

    private String buildKey(@Nullable String directory, String fileName, MinioCfg config) {
        String normalizedFileName = FileCfg.trim(fileName);
        if (!StringUtils.hasText(directory)) {
            return FileCfg.applyPrefix(normalizedFileName, config.getKeyPrefix());
        }
        return FileCfg.applyPrefix(FileCfg.trim(directory) + "/" + normalizedFileName, config.getKeyPrefix());
    }

    private String getObjectUrl(String key, MinioCfg config) {
        String normalizedKey = normalizeKey(key, config);
        if (StringUtils.hasText(config.getDomain())) {
            return FileCfg.url(config.getDomain(), config.getRootDirectory(), normalizedKey);
        }
        if (StringUtils.hasText(config.getEndpoint())) {
            String endpoint = normalizeEndpoint(config.getEndpoint());
            return FileCfg.url(endpoint + "/" + config.getBucket(), null, normalizedKey);
        }
        return normalizedKey;
    }

    private MinioCfg requireReadyConfig() {
        MinioCfg config = resolveConfig();
        if (!config.isEnabled()) {
            throw new BizException("error.storage.minio.disabled");
        }
        if (!config.isReady()) {
            throw new BizException("error.storage.minio.config-incomplete");
        }
        return config;
    }

    private MinioClient getOrCreateClient(MinioCfg config) {
        CachedClient current = cachedClient;
        String signature = config.clientSign();
        if (current != null && signature.equals(current.signature)) {
            return current.client;
        }
        synchronized (clientMonitor) {
            current = cachedClient;
            if (current != null && signature.equals(current.signature)) {
                return current.client;
            }
            MinioClient newClient = MinioClient.builder()
                .endpoint(normalizeEndpoint(config.getEndpoint()))
                .credentials(config.getAccessKey(), config.getSecretKey())
                .build();
            cachedClient = new CachedClient(signature, newClient);
            return newClient;
        }
    }

    private String normalizeEndpoint(String endpoint) {
        if (!StringUtils.hasText(endpoint)) {
            return endpoint;
        }
        String normalized = endpoint.trim();
        if (normalized.startsWith("http://") || normalized.startsWith("https://")) {
            return normalized;
        }
        return "http://" + normalized;
    }

    private MinioCfg resolveConfig() {
        return fileCfg.minio();
    }

    private String normalizeKey(String key, MinioCfg config) {
        if (!StringUtils.hasText(key)) {
            throw new BizException("error.storage.object-key-required");
        }
        return FileCfg.applyPrefix(FileCfg.trim(key), config.getKeyPrefix());
    }

    private String extractExtension(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "";
        }
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(index);
    }

    private static final class CachedClient {

        private final String signature;

        private final MinioClient client;

        private CachedClient(String signature, MinioClient client) {
            this.signature = signature;
            this.client = client;
        }
    }
}
