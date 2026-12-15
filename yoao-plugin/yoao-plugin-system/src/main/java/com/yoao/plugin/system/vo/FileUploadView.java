package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * fileupload视图对象。
 */
@Data
@Schema(description = "文件上传结果")
public class FileUploadView {

    /**
     * URL。
     */
    @Schema(description = "文件访问地址", example = "https://cdn.example.com/system/avatar/123.png")
    private String url;

    /**
     * 键。
     */
    @Schema(description = "对象Key", example = "yoao/dev/system/avatar/123.png")
    private String key;

    /**
     * original名称。
     */
    @Schema(description = "原始文件名", example = "avatar.png")
    private String originalName;

    @Schema(description = "封面图")
    private String coverImg;
}
