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
@Tag(name = "线上课程选择列表 DTO")
public class GetStudyOnlineSelectPageView implements Serializable {
    private static final long serialVersionUID = -3591682125645971046L;

    @Schema(description = "课程编号")
    private String code;

    @Schema(description = "课程名称")
    private String title;

    @Schema(description = "课程价格（/100）")
    private Integer unitPrice;

    @Schema(description = "原价划线价（/100）")
    @TableField(value = "initial_price")
    private Integer initialPrice;

    @Schema(description = "线上课程类型")
    @TableField(value = "study_type")
    private String studyType;

    @Schema(description = "线上课程类型名称")
    private String studyTypeName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "排序号")
    private Integer sortNo;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "音视频类型,父code:1202101271703258888390276")
    private String mediaType;

}
