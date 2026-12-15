package com.yoao.plugin.hl.vo.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 功能描述
 *
 * @author xl
 * @date 2020/9/17 10:18
 */
@Getter
@Setter
@ToString
@Tag(name = "未绑定专栏音视频列表页 DTO")
public class GetNotBindColumnOnlineStudyPageDTO implements Serializable {
    private static final long serialVersionUID = -3591682125645971046L;

    @Schema(name = "课程编号")
    private String code;

    @Schema(name = "课程名称")
    private String title;

    @Schema(name = "讲师名称")
    private String lecturerName;

    @Schema(name = "课程价格（/100）")
    private Integer unitPrice;

    @Schema(name = "原价划线价（/100）")
    @TableField(value = "initial_price")
    private Integer initialPrice;

    @Schema(name = "线上课程类型")
    @TableField(value = "study_type")
    private String studyType;

    @Schema(name = "讲师机构名称")
    private String lecturerOrganizationName;

    @Schema(name = "状态")
    private String status;

    @Schema(name = "音视频类型,父code:1202101271703258888390276")
    @TableField(value = "media_type")
    private String mediaType;
}
