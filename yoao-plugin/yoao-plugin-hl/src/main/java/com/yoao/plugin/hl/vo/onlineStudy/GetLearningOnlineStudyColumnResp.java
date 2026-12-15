package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * <p>
 * 移动端-正在学习（专栏）
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@Tag(name = "移动端-正在学习（专栏）")
public class GetLearningOnlineStudyColumnResp {

    private static final long serialVersionUID = 1L;

    @Schema(description = "专栏编码")
    private String columnCode;

    @Schema(description = "课程标题")
    private String title;

    @Schema(description = "课程名称")
    private String name;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "学科（类别）编码")
    private String categoryCode;

    @Schema(description = "学科（类别）名称")
    private String categoryName;

    @Schema(description = "子集数")
    private Integer subNum;

    @Schema(description = "已学集数")
    private Integer learnedNum;

    @Schema(description = "已学百分比（0-100）")
    private Integer learnedPercent;

    @Schema(description = "最近学习时间")
    private LocalDateTime lastLearnTime;

}
