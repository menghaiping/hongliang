package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 院校招生计划汇总统计
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "院校招生计划汇总统计")
public class EnrollmentSchoolMajorSummaryVO {

    @Schema(description = "公办-普通计划")
    private Integer publicNormal;

    @Schema(description = "公办-退役士兵计划")
    private Integer publicVeteran;

    @Schema(description = "公办-建档立卡计划")
    private Integer publicPoverty;

    @Schema(description = "公办-合计")
    private Integer publicTotal;

    @Schema(description = "民办-普通计划")
    private Integer privateNormal;

    @Schema(description = "民办-退役士兵计划")
    private Integer privateVeteran;

    @Schema(description = "民办-建档立卡计划")
    private Integer privatePoverty;

    @Schema(description = "民办-合计")
    private Integer privateTotal;

    @Schema(description = "合计-普通计划")
    private Integer totalNormal;

    @Schema(description = "合计-退役士兵计划")
    private Integer totalVeteran;

    @Schema(description = "合计-建档立卡计划")
    private Integer totalPoverty;

    @Schema(description = "合计-总计")
    private Integer grandTotal;
}
