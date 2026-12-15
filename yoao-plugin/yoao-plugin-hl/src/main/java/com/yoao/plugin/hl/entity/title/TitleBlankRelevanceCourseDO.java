package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 *
 * </p>
 *
 * @author tdd
 * @since 2024-05-08
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_title_blank_relevance_course")
@Schema(description = "TaskRelevanceCourseDO对象")
public class TitleBlankRelevanceCourseDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "create_by")
    private Long createBy;

    @TableField(value = "update_by")
    private Long updateBy;

    @TableField(value = "code")
    private String code;

    @Schema(description = "关联编码 唯一编码 如：版本号")
    @TableField(value = "relevance_code")
    private String relevanceCode;

    @Schema(description = "关联产品编码")
    @TableField(value = "relevance_product_code")
    private String relevanceProductCode;

    @Schema(description = "产品类型")
    @TableField(value = "product_type")
    private String productType;

    @Schema(description = "所属模块")
    @TableField(value = "belong_module")
    private String belongModule;

    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;


}
