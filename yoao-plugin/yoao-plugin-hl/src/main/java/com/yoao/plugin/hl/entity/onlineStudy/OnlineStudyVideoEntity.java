package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 16:26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_online_study_video")
@Tag(name = "OnlineStudyVideoDO对象", description = "音视频")
public class OnlineStudyVideoEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "线上课程编号")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "预告片资源")
    @TableField(value = "trailer_media")
    private String trailerMedia;

    @Schema(description = "正片资源")
    @TableField(value = "positive_media")
    private String positiveMedia;

    @Schema(description = "免费时长")
    @TableField(value = "free_time", updateStrategy = FieldStrategy.ALWAYS)
    private Integer freeTime;

    @Schema(description = "音视频时长")
    @TableField(value = "media_time", updateStrategy = FieldStrategy.ALWAYS)
    private Long mediaTime;

    @Schema(description = "资源类型")
    @TableField(value = "media_type")
    private String mediaType;

    @Schema(description = "字典播放类型，父code：1202101271703258888390276")
    @TableField(value = "default_play")
    private String defaultPlay;

    @Schema(description = "字典资源存储类型，链接、videoId")
    @TableField(value = "media_resource_type")
    private String mediaResourceType;

    @Schema(description = "素材编码")
    @TableField(value = "material_code")
    private String materialCode;

}
