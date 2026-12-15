package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 分页查询当前类目关联的所有实体
 * </p>
 *
 * @author myk
 * @since 2021-01-20
 */

@Schema(description = "分页查询当前类目关联的所有实体返回值")
@Data
public class PageQueryCategoryEntityResp implements Serializable {
    private static final long serialVersionUID = -32134324;

    @Schema(description = "产品的id")
    private Long id;

    @Schema(description = "产品分类字典编号")
    private String productClassificationCode;

    @Schema(description = "产品分类字典名称,线上课程,线下课程")
    private String productClassificationName;

    @Schema(description = "产品的code")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "图片")
    private String image;

    @Schema(description = "类型 code 例如：单课 组合课    图文 等等.....")
    private String type;

    @Schema(description = "类型 例如：单课 组合课    图文 等等.....")
    private String typeName;

    @Schema(description = "状态code")
    private String status;

    @Schema(description = "状态Name")
    private String statusName;


}
