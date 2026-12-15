package com.yoao.plugin.system.service;

import com.yoao.boot.common.SnowflakeIdGenerator;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.storage.FileStorageService;
import com.yoao.boot.storage.StorageUploadResult;
import com.yoao.boot.utils.DateUtil;
import com.yoao.boot.utils.VideoUtil;
import com.yoao.plugin.system.dto.Base64FileUploadRequest;
import com.yoao.plugin.system.vo.FileUploadView;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储领域服务。
 */
@Service
@Slf4j
public class FileStorageDomainService {

    private static final long MAX_AVATAR_SIZE = 2L * 1024L * 1024L;
    private static final long MAX_COMMON_FILE_SIZE = 20L * 1024L * 1024L;
    private static final String AVATAR_UPLOAD_DIR = "system/avatar";
    private static final String COMMON_UPLOAD_DIR = "system/common";

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    /**
     * 上传公共文件，供后台和移动端复用。
     */
    public FileUploadView uploadCommon(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("error.plugin.system.file.required");
        }
        if (file.getSize() > MAX_COMMON_FILE_SIZE) {
            throw new BizException("error.plugin.system.file.too-large");
        }
        StorageUploadResult result = fileStorageService.uploadAutoKey(COMMON_UPLOAD_DIR +"/"+ DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD), file);
        return buildUploadView(result, file.getOriginalFilename());
    }

    /**
     * 通过 Base64 上传公共文件，供后台和移动端复用。
     */
    public FileUploadView uploadCommonBase64(Base64FileUploadRequest request) {
        if (request == null || !StringUtils.hasText(request.getBase64())) {
            throw new BizException("error.plugin.system.file.base64-required");
        }
        Base64Payload payload = parseBase64(request.getBase64(), request.getContentType());
        if (payload.getContent().length == 0) {
            throw new BizException("error.plugin.system.file.required");
        }
        if (payload.getContent().length > MAX_COMMON_FILE_SIZE) {
            throw new BizException("error.plugin.system.file.too-large");
        }

        String originalName = normalizeOriginalName(request.getOriginalName());
        String extension = resolveExtension(originalName, payload.getContentType());
        String fileName = snowflakeIdGenerator.nextId() + extension;
        String key = COMMON_UPLOAD_DIR +"/"+ DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD) + "/" + fileName;
        StorageUploadResult result = fileStorageService.upload(key, payload.getContent());
        return buildUploadView(result, StringUtils.hasText(originalName) ? originalName : fileName);
    }

    public FileUploadView uploadVideo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("error.plugin.system.file.required");
        }
        StorageUploadResult result = fileStorageService.uploadAutoKey(COMMON_UPLOAD_DIR +"/"+ DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD), file);
        String coverImg = getVideoCovert(result.getUrl());
        FileUploadView fileUploadView = buildUploadView(result, file.getOriginalFilename());
        fileUploadView.setCoverImg(coverImg);
        return fileUploadView;
    }

    /**
     * 上传头像。
     */
    public FileUploadView uploadAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("error.plugin.system.file.avatar-required");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BizException("error.plugin.system.file.avatar-too-large");
        }
        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType) || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BizException("error.plugin.system.file.avatar-only-image");
        }
        StorageUploadResult result = fileStorageService.uploadAutoKey(AVATAR_UPLOAD_DIR +"/"+ DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD), file);
        return buildUploadView(result, file.getOriginalFilename());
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

    private FileUploadView buildUploadView(StorageUploadResult result, String originalName) {
        FileUploadView view = new FileUploadView();
        view.setUrl(result.getUrl());
        view.setKey(result.getKey());
        view.setOriginalName(originalName);
        return view;
    }

    private String getVideoCovert(String url) {
        try {
            String base64 = VideoUtil.captureThumbnailAsBase64(url, 1, "png");
            Base64Payload payload = parseBase64(base64, "image/png");

            String fileName = snowflakeIdGenerator.nextId() + ".png";
            String key = COMMON_UPLOAD_DIR +"/"+ DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD) + "/" + fileName;
            StorageUploadResult result = fileStorageService.upload(key, payload.getContent());
            return result.getUrl();
        } catch (Exception e) {
            log.error("视频截图失败：{}", e.getMessage(), e);
            return "";
        }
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
}