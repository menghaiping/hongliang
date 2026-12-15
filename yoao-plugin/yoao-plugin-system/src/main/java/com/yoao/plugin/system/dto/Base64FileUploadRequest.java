package com.yoao.plugin.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Base64 文件上传请求。
 */
@Data
@Schema(description = "Base64 文件上传请求")
public class Base64FileUploadRequest {

    /**
     * Base64 文件内容，支持纯 Base64 或 data:*;base64, 前缀格式。
     */
    @NotBlank(message = "Base64 内容不能为空")
    @Schema(description = "Base64 文件内容", required = true)
    private String base64;

    /**
     * 原始文件名。
     */
    @Schema(description = "原始文件名", example = "avatar.png")
    private String originalName;

    /**
     * 文件内容类型。
     */
    @Schema(description = "文件内容类型", example = "image/png")
    private String contentType;
}