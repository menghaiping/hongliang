package com.yoao.boot.storage;

import com.yoao.boot.exception.BizException;
import com.yoao.boot.file.config.FileCfg;
import com.yoao.boot.file.config.FileKeys;
import com.yoao.boot.file.minio.MinioStorageService;
import com.yoao.boot.file.minio.MinioUploadResult;
import com.yoao.boot.file.tos.TosStorageService;
import com.yoao.boot.file.tos.TosUploadResult;
import java.io.InputStream;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private final TosStorageService tosStorageService;

    private final MinioStorageService minioStorageService;

    private final FileCfg fileCfg;

    public FileStorageService(TosStorageService tosStorageService,
                              MinioStorageService minioStorageService,
                              FileCfg fileCfg) {
        this.tosStorageService = tosStorageService;
        this.minioStorageService = minioStorageService;
        this.fileCfg = fileCfg;
    }

    public StorageUploadResult upload(String key, byte[] content) {
        String platform = fileCfg.platform();
        if (FileKeys.PLATFORM_MINIO.equals(platform)) {
            return fromMinio(minioStorageService.upload(key, content));
        }
        if (FileKeys.PLATFORM_TOS.equals(platform)) {
            return fromTos(tosStorageService.upload(key, content));
        }
        throw unsupportedPlatform(platform);
    }

    public StorageUploadResult upload(String key, InputStream inputStream) {
        String platform = fileCfg.platform();
        if (FileKeys.PLATFORM_MINIO.equals(platform)) {
            return fromMinio(minioStorageService.upload(key, inputStream));
        }
        if (FileKeys.PLATFORM_TOS.equals(platform)) {
            return fromTos(tosStorageService.upload(key, inputStream));
        }
        throw unsupportedPlatform(platform);
    }

    public StorageUploadResult upload(String key, MultipartFile file) {
        String platform = fileCfg.platform();
        if (FileKeys.PLATFORM_MINIO.equals(platform)) {
            return fromMinio(minioStorageService.upload(key, file));
        }
        if (FileKeys.PLATFORM_TOS.equals(platform)) {
            return fromTos(tosStorageService.upload(key, file));
        }
        throw unsupportedPlatform(platform);
    }

    public StorageUploadResult uploadAutoKey(@Nullable String directory, MultipartFile file) {
        String platform = fileCfg.platform();
        if (FileKeys.PLATFORM_MINIO.equals(platform)) {
            return fromMinio(minioStorageService.uploadAutoKey(directory, file));
        }
        if (FileKeys.PLATFORM_TOS.equals(platform)) {
            return fromTos(tosStorageService.uploadAutoKey(directory, file));
        }
        throw unsupportedPlatform(platform);
    }

    public void delete(String key) {
        String platform = fileCfg.platform();
        if (FileKeys.PLATFORM_MINIO.equals(platform)) {
            minioStorageService.delete(key);
            return;
        }
        if (FileKeys.PLATFORM_TOS.equals(platform)) {
            tosStorageService.delete(key);
            return;
        }
        throw unsupportedPlatform(platform);
    }

    private StorageUploadResult fromTos(TosUploadResult result) {
        return new StorageUploadResult(
            FileKeys.PLATFORM_TOS,
            result.getBucket(),
            result.getKey(),
            result.getEtag(),
            result.getUrl()
        );
    }

    private StorageUploadResult fromMinio(MinioUploadResult result) {
        return new StorageUploadResult(
            FileKeys.PLATFORM_MINIO,
            result.getBucket(),
            result.getKey(),
            result.getEtag(),
            result.getUrl()
        );
    }

    private BizException unsupportedPlatform(String platform) {
        return new BizException("error.storage.unsupported-platform:" + platform);
    }
}
