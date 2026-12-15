package com.yoao.plugin.hl.entity.category;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 展示类目关联内容
 * </p>
 *
 * @author myk
 * @since 2021-01-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_category_display_entity")
@Tag(name = "CategoryDisplayEntityDO对象", description = "展示类目关联内容")
public class CategoryDisplayEntityEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "字典关联类型内容、类目")
    @TableField(value = "join_type")
    private String joinType;

    @Schema(description = "字典内容类型具体内容+类目")
    @TableField(value = "entity_type")
    private String entityType;

    @Schema(description = "内容ID")
    @TableField(value = "entity_id")
    private Long entityId;

    @Schema(description = "内容编号")
    @TableField(value = "entity_code")
    private String entityCode;

    @Schema(description = "内容排序序号")
    @TableField(value = "sort_no", updateStrategy = FieldStrategy.ALWAYS)
    private Integer sortNo;

    @Schema(description = "展示类目编号")
    @TableField(value = "category_display_code")
    private String categoryDisplayCode;

    @Schema(description = "code")
    @TableField(value = "code")
    private String code;


}
