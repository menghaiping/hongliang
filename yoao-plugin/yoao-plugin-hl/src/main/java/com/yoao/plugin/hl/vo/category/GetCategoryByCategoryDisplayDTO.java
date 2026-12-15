package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * GetCategoryByCategoryDisplayDTO
 * </p>
 *
 * @author myk
 * @since 2020-12-14
 */
@Data
@Schema(description = "GetCategoryByCategoryDisplayDTO")
public class GetCategoryByCategoryDisplayDTO implements Serializable {

    private static final long serialVersionUID = 1L;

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
