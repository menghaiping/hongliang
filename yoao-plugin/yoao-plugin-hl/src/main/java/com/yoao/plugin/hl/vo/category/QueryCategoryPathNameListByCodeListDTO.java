package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * QueryCategoryPathNameListByCodeListDTO
 * </p>
 *
 * @author myk
 * @since 2021-01-12
 */

@Data
@Schema(description = "QueryCategoryPathNameListByCodeListDTO")
public class QueryCategoryPathNameListByCodeListDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    @Schema(description = "类目编号")
    private Long id;

    @Schema(description = "类目编号")
    private String code;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "类目类别")
    private String categoryType;

    @Schema(description = "类目板块")
    private String businessSegmentCode;

    @Schema(description = "pathId")
    private String pathId;

    @Schema(description = "pathName")
    private String pathName;

    @Schema(description = "类目是否删除、1：删除、0：未删除")
    private Integer isDelete;
}
