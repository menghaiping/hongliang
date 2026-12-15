package com.yoao.plugin.hl.entity.category;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 展示类目
 * </p>
 *
 * @author myk
 * @since 2021-01-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_category_display")
@Tag(name = "CategoryDisplayDO对象", description = "展示类目")
public class CategoryDisplayEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "code")
    @TableField(value = "code")
    private String code;

    @Schema(description = "类目配置编号")
    @TableField(value = "category_display_config_code")
    private String categoryDisplayConfigCode;

    @Schema(description = "类目名称")
    @TableField(value = "category_name")
    private String categoryName;

    @Schema(description = "层级拼接字符串")
    @TableField(value = "tree_encode")
    private String treeEncode;

    @Schema(description = "是否有叶子节点")
    @TableField(value = "is_leaf")
    private String isLeaf;

    @Schema(description = "父编码")
    @TableField(value = "parent_code")
    private String parentCode;

    @Schema(description = "图标")
    @TableField(value = "img_icon")
    private String imgIcon;

    @Schema(description = "类目名称>拼接")
    @TableField(value = "path_name")
    private String pathName;

    @Schema(description = "类目id逗号拼接")
    @TableField(value = "path_id")
    private String pathId;

    @Schema(description = "字典同步状态，待同步、已同步、同步失败")
    @TableField(value = "sync_product_status")
    private String syncProductStatus;

    @Schema(description = "同步时间")
    @TableField(value = "sync_product_time")
    private LocalDateTime syncProductTime;

    @Schema(description = "同步结果")
    @TableField(value = "sync_product_result")
    private String syncProductResult;


}
