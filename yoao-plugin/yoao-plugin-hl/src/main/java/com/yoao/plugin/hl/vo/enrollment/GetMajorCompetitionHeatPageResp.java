package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 专业竞争热度查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "专业竞争热度查询响应")
public class GetMajorCompetitionHeatPageResp {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "专科专业代码")
    private String juniorCode;

    @Schema(description = "专科专业名称")
    private String juniorName;

    @Schema(description = "本科专业代码")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "年份")
    private Integer year;

    @Schema(description = "关注度（查询次数）")
    private Integer attentionCount;

    @Schema(description = "竞争热度等级（1-低，2-中，3-高，4-极高）")
    private Integer heatLevel;

    @Schema(description = "竞争热度描述（冷门、一般、热门、极热）")
    private String heatDescription;

    @Schema(description = "招生计划人数")
    private Integer planCount;

    @Schema(description = "报考人数")
    private Integer applicantCount;

    @Schema(description = "报录比（报考人数/招生计划）")
    private Double admissionRatio;

    @Schema(description = "备注")
    private String remark;
}
