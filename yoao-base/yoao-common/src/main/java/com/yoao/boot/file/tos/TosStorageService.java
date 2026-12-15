package com.yoao.boot.file.tos;

import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
import com.volcengine.tos.TosException;
import com.volcengine.tos.model.object.DeleteObjectInput;
import com.volcengine.tos.model.object.GetObjectV2Input;
import com.volcengine.tos.model.object.GetObjectV2Output;
import com.volcengine.tos.model.object.ObjectMetaRequestOptions;
import com.volcengine.tos.model.object.PutObjectBasicInput;
import com.volcengine.tos.model.object.PutObjectInput;
import com.volcengine.tos.model.object.PutObjectOutput;
import com.yoao.boot.common.SnowflakeIdGenerator;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.file.config.ContentTypeResolver;
import com.yoao.boot.file.config.FileCfg;
import com.yoao.boot.file.config.TosCfg;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class TosStorageService implements DisposableBean {

    private final SnowflakeIdGenerator snowflakeIdGenerator;

    private final FileCfg fileCfg;

    private final Object clientMonitor = new Object();

    private volatile CachedClient cachedClient;

    public TosStorageService(SnowflakeIdGenerator snowflakeIdGenerator, FileCfg fileCfg) {
        this.snowflakeIdGenerator = snowflakeIdGenerator;
        this.fileCfg = fileCfg;
    }

    public boolean isEnabled() {
        return resolveConfig().isEnabled();
    }

    public String getBucket() {
        return resolveConfig().getBucket();
    }

    public TosUploadResult upload(String key, byte[] content) {
        return upload(key, content, null);
    }

    public TosUploadResult upload(String key, InputStream inputStream) {
        try {
            return upload(key, StreamUtils.copyToByteArray(inputStream), null);
        } catch (IOException e) {
            throw new BizException("读取上传流失败");
        }
    }

    public TosUploadResult upload(String key, MultipartFile file) {
        try {
            return upload(key, file.getBytes(), file.getContentType());
        } catch (IOException e) {
            throw new BizException("读取上传文件失败");
        }
    }

    public TosUploadResult uploadAutoKey(@Nullable String directory, MultipartFile file) {
        String extension = extractExtension(file.getOriginalFilename());
        String key = buildKey(directory, snowflakeIdGenerator.nextId() + extension);
        return upload(key, file);
    }

    private TosUploadResult upload(String key, byte[] content, @Nullable String contentType) {
        TosCfg config = requireReadyConfig();
        TOSV2 tosClient = getOrCreateClient(config);
        String normalizedKey = normalizeKey(key, config);
        try (InputStream inputStream = StreamUtils.nonClosing(new java.io.ByteArrayInputStream(content))) {
            PutObjectBasicInput basicInput = new PutObjectBasicInput()
                .setBucket(config.getBucket())
                .setKey(normalizedKey);
            PutObjectInput input = new PutObjectInput()
                .setPutObjectBasicInput(basicInput)
                .setContent(inputStream);
            // 保证浏览器在线预览，而不是当成附件下载
            ObjectMetaRequestOptions options = new ObjectMetaRequestOptions()
                .setContentDisposition(ContentTypeResolver.CONTENT_DISPOSITION_INLINE);
            String resolved = ContentTypeResolver.resolve(contentType, normalizedKey);
            if (StringUtils.hasText(resolved)) {
                options.setContentType(resolved);
            }
            input.setOptions(options);
            PutObjectOutput output = tosClient.putObject(input);
            return new TosUploadResult(
                config.getBucket(),
                normalizedKey,
                output.getEtag(),
                getObjectUrl(normalizedKey, config)
            );
        } catch (TosException e) {
            throw new BizException("上传文件到 TOS 失败：" + e.getMessage());
        } catch (IOException e) {
            throw new BizException("读取上传内容失败");
        }
    }

    public byte[] download(String key) {
        TosCfg config = requireReadyConfig();
        TOSV2 tosClient = getOrCreateClient(config);
        String normalizedKey = normalizeKey(key, config);
        GetObjectV2Input input = new GetObjectV2Input()
            .setBucket(config.getBucket())
            .setKey(normalizedKey);
        try (GetObjectV2Output output = tosClient.getObject(input)) {
            if (output == null || output.getContent() == null) {
                return null;
            }
            return StreamUtils.copyToByteArray(output.getContent());
        } catch (TosException e) {
            throw new BizException("从 TOS 下载文件失败：" + e.getMessage());
        } catch (IOException e) {
            throw new BizException("读取下载内容失败");
        }
    }

    public void delete(String key) {
        TosCfg config = requireReadyConfig();
        TOSV2 tosClient = getOrCreateClient(config);
        DeleteObjectInput input = new DeleteObjectInput()
            .setBucket(config.getBucket())
            .setKey(normalizeKey(key, config));
        try {
            tosClient.deleteObject(input);
        } catch (TosException e) {
            throw new BizException("删除 TOS 文件失败：" + e.getMessage());
        }
    }

    public String buildKey(@Nullable String directory, String fileName) {
        return buildKey(directory, fileName, resolveConfig());
    }

    private String buildKey(@Nullable String directory, String fileName, TosCfg config) {
        String normalizedFileName = FileCfg.trim(fileName);
        if (!StringUtils.hasText(directory)) {
            return FileCfg.applyPrefix(normalizedFileName, config.getKeyPrefix());
        }
        return FileCfg.applyPrefix(FileCfg.trim(directory) + "/" + normalizedFileName, config.getKeyPrefix());
    }

    public String getObjectUrl(String key) {
        return getObjectUrl(key, resolveConfig());
    }

    private String getObjectUrl(String key, TosCfg config) {
        String normalizedKey = normalizeKey(key, config);
        if (StringUtils.hasText(config.getDomain())) {
            return FileCfg.url(config.getDomain(), normalizedKey);
        }
        if (StringUtils.hasText(config.getEndpoint())) {
            String endpoint = normalizeEndpoint(config.getEndpoint());
            return FileCfg.url(endpoint + "/" + config.getBucket(), null, normalizedKey);
        }
        return normalizedKey;
    }

    private TosCfg requireReadyConfig() {
        TosCfg config = resolveConfig();
        if (!config.isEnabled()) {
            throw new BizException("TOS 未启用");
        }
        if (!config.isReady()) {
            throw new BizException("TOS 配置不完整");
        }
        return config;
    }

    private TOSV2 getOrCreateClient(TosCfg config) {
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
            if (current != null) {
                closeClient(current.client);
            }
            TOSV2 newClient = new TOSV2ClientBuilder().build(
                config.getRegion(),
                config.getEndpoint(),
                config.getAccessKey(),
                config.getSecretKey()
            );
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
        return "https://" + normalized;
    }

    private TosCfg resolveConfig() {
        return fileCfg.tos();
    }

    private String normalizeKey(String key, TosCfg config) {
        if (!StringUtils.hasText(key)) {
            throw new BizException("对象 Key 不能为空");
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

    private void closeClient(TOSV2 client) {
        if (client == null) {
            return;
        }
        try {
            client.close();
        } catch (IOException ex) {
            // 忽略关闭失败，下次请求时重新构建客户端。
        }
    }

    @Override
    public void destroy() {
        CachedClient current = cachedClient;
        cachedClient = null;
        if (current != null) {
            closeClient(current.client);
        }
    }

    private static final class CachedClient {

        private final String signature;

        private final TOSV2 client;

        private CachedClient(String signature, TOSV2 client) {
            this.signature = signature;
            this.client = client;
        }
    }
}
