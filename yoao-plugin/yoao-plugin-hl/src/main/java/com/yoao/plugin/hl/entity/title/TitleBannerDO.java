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
 * @since 2024-03-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_title_banner")

public class TitleBannerDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "题目版本编码")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "素材类型")
    @TableField(value = "material_type")
    private String materialType;

    @Schema(description = "素材地址")
    @TableField(value = "material_path")
    private String materialPath;

    @Schema(description = "排序")
    @TableField(value = "material_sort")
    private Long materialSort;

    @Schema(description = "关联code")
    @TableField(value = "relevance_code")
    private String relevanceCode;

    @Schema(description = "内容类型")
    @TableField(value = "content_type")
    private String contentType;

    @Schema(description = "视频封面图")
    @TableField(value = "video_cover_img")
    private String videoCoverImg;

    @Schema(description = "封面图类型")
    @TableField(value = "cover_type")
    private String coverType;

    @Schema(description = "视频上传方式")
    @TableField(value = "file_upload_type")
    private String fileUploadType;

    @Schema(description = "音视频时长(秒)")
    @TableField(value = "media_time")
    private Long mediaTime;

    @Schema(description = "素材名称")
    @TableField(value = "material_name")
    private String materialName;

}
