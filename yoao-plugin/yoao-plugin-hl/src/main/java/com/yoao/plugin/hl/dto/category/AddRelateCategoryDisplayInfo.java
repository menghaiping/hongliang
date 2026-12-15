package com.yoao.plugin.hl.dto.category;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

/**
 * @ClassName AddRelateCategoryDisplayInfo
 * @Author CYS
 * @Date 2025/7/8 16:34
 * @Description
 **/
@Data
@Tag(name = "绑定类目-info")
public class AddRelateCategoryDisplayInfo {

    @Schema(description = "关联的内容id")
    private Long entityId;

    @Schema(description = "关联的内容code", required = true)
    private String entityCode;

}
