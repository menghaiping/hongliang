package com.yoao.plugin.hl.service.upload;

import com.yoao.boot.common.SnowflakeIdGenerator;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.storage.FileStorageService;
import com.yoao.boot.storage.StorageUploadResult;
import com.yoao.boot.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;

/**
 * @ClassName UploadService
 * @Author CYS
 * @Date 2026/7/20 9:30
 * @Description
 **/
@Service
public class UploadService {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    private static final long MAX_COMMON_FILE_SIZE = 20L * 1024L * 1024L;

    private static final String COMMON_UPLOAD_DIR = "system/common";

    public String uploadCommonBase64(String base64, String name) {
        if (!StringUtils.hasText(base64)) {
            throw new BizException("error.plugin.system.file.base64-required");
        }
        Base64Payload payload = parseBase64(base64, "image/jpg");
        if (payload.getContent().length == 0) {
            throw new BizException("error.plugin.system.file.required");
        }
        if (payload.getContent().length > MAX_COMMON_FILE_SIZE) {
            throw new BizException("error.plugin.system.file.too-large");
        }

        String originalName = normalizeOriginalName(name);
        String extension = resolveExtension(originalName, payload.getContentType());
        String fileName = snowflakeIdGenerator.nextId() + extension;
        String key = COMMON_UPLOAD_DIR +"/"+ DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD) + "/" + fileName;
        StorageUploadResult result = fileStorageService.upload(key, payload.getContent());
        return result.getUrl();
    }

    private static final class Base64Payload {

        private final byte[] content;

        private final String contentType;

        private Base64Payload(byte[] content, String contentType) {
            this.content = content;
            this.contentType = contentType;
        }

        private byte[] getContent() {
            return content;
        }

        private String getContentType() {
            return contentType;
        }
    }

    private Base64Payload parseBase64(String value, String fallbackContentType) {
        String content = value.trim();
        String contentType = fallbackContentType;
        if (content.startsWith("data:")) {
            int commaIndex = content.indexOf(',');
            if (commaIndex < 0) {
                throw new BizException("error.plugin.system.file.base64-invalid");
            }
            String metadata = content.substring(5, commaIndex);
            if (!metadata.toLowerCase(Locale.ROOT).contains(";base64")) {
                throw new BizException("error.plugin.system.file.base64-invalid");
            }
            int semicolonIndex = metadata.indexOf(';');
            if (semicolonIndex > 0) {
                contentType = metadata.substring(0, semicolonIndex);
            }
            content = content.substring(commaIndex + 1);
        }
        content = content.replaceAll("\\s", "");
        if (!StringUtils.hasText(content)) {
            throw new BizException("error.plugin.system.file.base64-required");
        }
        try {
            return new Base64Payload(Base64.getDecoder().decode(content), contentType);
        } catch (IllegalArgumentException ex) {
            throw new BizException("error.plugin.system.file.base64-invalid");
        }
    }

    private String normalizeOriginalName(String originalName) {
        if (!StringUtils.hasText(originalName)) {
            return null;
        }
        String fileName = StringUtils.getFilename(originalName.trim());
        return StringUtils.hasText(fileName) ? fileName : null;
    }

    private String resolveExtension(String originalName, String contentType) {
        String extension = extractExtension(originalName);
        if (StringUtils.hasText(extension)) {
            return extension;
        }
        if (!StringUtils.hasText(contentType)) {
            return "";
        }
        String normalized = contentType.trim().toLowerCase(Locale.ROOT);
        if ("image/jpeg".equals(normalized) || "image/jpg".equals(normalized)) {
            return ".jpg";
        }
        if ("image/png".equals(normalized)) {
            return ".png";
        }
        if ("image/gif".equals(normalized)) {
            return ".gif";
        }
        if ("image/webp".equals(normalized)) {
            return ".webp";
        }
        if ("image/bmp".equals(normalized)) {
            return ".bmp";
        }
        if ("application/pdf".equals(normalized)) {
            return ".pdf";
        }
        if ("application/json".equals(normalized)) {
            return ".json";
        }
        if ("application/zip".equals(normalized)) {
            return ".zip";
        }
        if ("text/plain".equals(normalized)) {
            return ".txt";
        }
        return "";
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
}
