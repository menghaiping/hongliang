package com.yoao.plugin.hl.entity.category;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 展示类目配置
 * </p>
 *
 * @author myk
 * @since 2021-01-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_category_display_config")
@Tag(name = "CategoryDisplayConfigDO对象", description = "展示类目配置")
public class CategoryDisplayConfigEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "code")
    @TableField(value = "code")
    private String code;

    @Schema(description = "展示分类名称")
    @TableField(value = "name")
    private String name;

    @Schema(description = "说明")
    @TableField(value = "describe")
    private String describe;

    @Schema(description = "字典类目类别")
    @TableField(value = "category_type")
    private String categoryType;

    @Schema(description = "类目层级")
    @TableField(value = "category_max_level")
    private Integer categoryMaxLevel;

    @Schema(description = "字典类目级别系统级、应用级")
    @TableField(value = "category_model_type")
    private String categoryModelType;

    @Schema(description = "字典内容关联方式单处关联、多处关联")
    @TableField(value = "join_condition")
    private String joinCondition;

    @Schema(description = "字典状态")
    @TableField(value = "status")
    private String status;

    @Schema(description = "是否只能关联子节点")
    @TableField(value = "is_join_directory")
    private String isJoinDirectory;

    @Schema(description = "类目类型")
    @TableField(value = "category_biz_type")
    private String categoryBizType;


}
