package com.yoao.plugin.hl.dto.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 获取当前类目已关联的类目
 * </p>
 *
 * @author myk
 * @since 2020-12-14
 */
@Data
@Schema(description = "获取当前类目已关联的类目请求")
public class GetCategoryByCategoryDisplayResp implements Serializable {
    private static final long serialVersionUID = 11234123;

    @Schema(description = "关联类型，展示类目/基础类目")
    private String type;

    @Schema(description = "关联类型，展示类目/基础类目")
    private String typeName;

    @Schema(description = "name")
    private String name;

    @Schema(description = "entityCode")
    private String entityCode;

    @Schema(description = "entityId")
    private Long entityId;


}
