package com.yoao.boot.storage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StorageUploadResult {

    private String platform;

    private String bucket;

    private String key;

    private String etag;

    private String url;
}
