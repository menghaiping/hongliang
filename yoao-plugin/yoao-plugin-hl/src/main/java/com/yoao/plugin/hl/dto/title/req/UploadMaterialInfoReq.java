package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/16 21:39
 */
@Data
public class UploadMaterialInfoReq {
    @Schema(description = "素材类型 父：115990981956848888665862")
    private String materialType;

    @Schema(description = "素材地址")
    private String materialPath;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "字数限制")
    private Integer maxLength;
}
