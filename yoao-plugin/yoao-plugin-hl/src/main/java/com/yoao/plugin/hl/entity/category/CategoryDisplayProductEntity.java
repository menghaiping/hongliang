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
 * 类目产品列表
 * </p>
 *
 * @author myk
 * @since 2021-01-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_category_display_product")
@Tag(name = "CategoryDisplayProductDO对象", description = "类目产品列表")
public class CategoryDisplayProductEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "产品编号")
    @TableField(value = "product_code")
    private String productCode;

    @Schema(description = "字典订单产品类型code如线下课程，线上课程")
    @TableField(value = "product_type")
    private String productType;

    @Schema(description = "类目编号")
    @TableField(value = "category_display_code")
    private String categoryDisplayCode;

    @Schema(description = "层级拼接字符串")
    @TableField(value = "tree_encode")
    private String treeEncode;

    @Schema(description = "内容排序序号")
    @TableField(value = "sort_no")
    private Integer sortNo;

}
