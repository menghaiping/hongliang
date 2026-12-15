package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 根据codeList 查询所有的类目pathName,类目信息,板块信息
 * </p>
 *
 * @author myk
 * @since 2021-01-12
 */

@EqualsAndHashCode(callSuper = true)
@Data
public class QueryCategoryPathNameListByCodeListResp extends BaseVO {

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
