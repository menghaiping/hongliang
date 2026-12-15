package com.yoao.boot.file.tos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * tosupload结果对象。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TosUploadResult {

    /**
     * 。
     */
    private String bucket;

    /**
     * 键。
     */
    private String key;

    /**
     * ETag。
     */
    private String etag;

    /**
     * URL。
     */
    private String url;
}
