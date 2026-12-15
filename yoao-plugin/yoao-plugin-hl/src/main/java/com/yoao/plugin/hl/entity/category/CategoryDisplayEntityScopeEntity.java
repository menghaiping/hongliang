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
 * 展示类目内容关联范围
 * </p>
 *
 * @author myk
 * @since 2021-01-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_category_display_entity_scope")
@Tag(name = "CategoryDisplayEntityScopeDO对象", description = "展示类目内容关联范围")
public class CategoryDisplayEntityScopeEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "类目配置编号")
    @TableField(value = "category_display_config_code")
    private String categoryDisplayConfigCode;

    @Schema(description = "字典内容类型，树状")
    @TableField(value = "entity_biz_type")
    private String entityBizType;


}
