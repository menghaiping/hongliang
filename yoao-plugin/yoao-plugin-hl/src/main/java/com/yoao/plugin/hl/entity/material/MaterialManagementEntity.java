package com.yoao.plugin.hl.entity.material;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 素材管理
 * </p>
 *
 * @author myk
 * @since 2026-10-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("t_material_management")
@Tag(name = "MaterialManagementEntity对象", description = "素材管理")
public class MaterialManagementEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "code")
    @TableField(value = "code")
    private String code;

    @Schema(description = "类目名称")
    @TableField(value = "category_name")
    private String categoryName;

    @Schema(description = "层级拼接字符串")
    @TableField(value = "tree_encode")
    private String treeEncode;

    @Schema(description = "1表示叶子节点,0表示有子节点")
    @TableField(value = "is_leaf")
    private String isLeaf;

    @Schema(description = "父编码")
    @TableField(value = "parent_code")
    private String parentCode;

    @Schema(description = "类目名称>拼接")
    @TableField(value = "path_name")
    private String pathName;

    @Schema(description = "类目id编号拼接")
    @TableField(value = "path_id")
    private String pathId;

    @Schema(description = "正片资源")
    @TableField(value = "positive_media")
    private String positiveMedia;

    @Schema(description = "音视频时长(秒)")
    @TableField(value = "media_time")
    private Long mediaTime;

    @Schema(description = "资源类型")
    @TableField(value = "media_type")
    private String mediaType;

    @Schema(description = "字典默认展示类型，同字典资源类型 音频、视频")
    @TableField(value = "default_play")
    private String defaultPlay;

    @Schema(description = "字典资源存储类型，link、videoId")
    @TableField(value = "media_resource_type")
    private String mediaResourceType;

    @Schema(description = "封面图")
    @TableField(value = "cover_img")
    private String coverImg;

}
