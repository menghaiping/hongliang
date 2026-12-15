package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 专科专业 → 对照本科专业 的招生计划中间行（Mapper 查询结果，Service 转为 PlanItem）
 * </p>
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "对照专业招生计划中间行")
public class JuniorMajorPlanRow {

    @Schema(description = "本科专业代码")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "公办院校计划数")
    private Integer publicPlan;

    @Schema(description = "民办院校计划数")
    private Integer privatePlan;

    @Schema(description = "合计计划数")
    private Integer totalPlan;
}
