package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 院校招生计划明细行（门户页「院校招生计划查询」专用）
 * </p>
 * <p>
 * 粒度说明：一行 = 招生年度 × 招生院校 × 考试专业类别 × 计划类型，
 * 与「专业招生计划查询」(queryByMajor) 的口径不同 —— 后者把普通/退役/建档立卡
 * 压成同一行的三列，而本 VO 一行只承载一种计划类型，前端可直接按行渲染
 * 「116人 / 54人 / 4人」这种三段式明细。
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "院校招生计划明细行（专业 × 计划类型）")
public class GetEnrollmentSchoolMajorPlanRowResp {

    @Schema(description = "主键ID（同一分组取最小ID，仅用于前端列表key）")
    private Long id;

    @Schema(description = "招生年度")
    private Integer year;

    @Schema(description = "院校代码（优先教育部代码，缺失时回退河南招生代号）")
    private String schoolCode;

    @Schema(description = "院校名称")
    private String schoolName;

    @Schema(description = "院校类别（公办/民办），计划表为空时回退院校字典")
    private String schoolType;

    @Schema(description = "考试专业类别代号（如 D4），非国标专业代码")
    private String majorCode;

    @Schema(description = "专业名称（已剥离「(学制三年)」这类括注，用于页面展示）")
    private String majorName;

    @Schema(description = "专业名称原文（保留库内括注，便于核对清洗规则）")
    private String majorNameRaw;

    @Schema(description = "学制原文（如 3），前端拼「年」展示")
    private String durationYears;

    @Schema(description = "计划类型（normal-普通，veteran-退役士兵，poverty-建档立卡）")
    private String planType;

    @Schema(description = "计划类型展示名（普通计划/退役大学生士兵/建档立卡）")
    private String planTypeName;

    @Schema(description = "该计划类型的招生人数")
    private Integer planCount;

    @Schema(description = "学费（元/年）")
    private String tuitionFee;

    @Schema(description = "住宿费（元/年）")
    private String accommodationFee;

    @Schema(description = "办学地点（来自计划表地址列）")
    private String studyLocation;

    @Schema(description = "备注")
    private String remark;
}
