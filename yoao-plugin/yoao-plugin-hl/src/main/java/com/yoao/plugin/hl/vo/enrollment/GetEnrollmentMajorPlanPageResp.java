package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 专业招生计划查询响应（门户「按专业查询招生计划」，三类计划合并成一行）
 * </p>
 * <p>
 * 为什么不复用 GetEnrollmentSchoolMajorPageResp：那个 VO 服务的是 enrollment_school_major
 * （院校 × 国标专业名单），它的 normal_plan / veteran_plan / poverty_plan / total_plan 只是
 * ETL 从 enrollment_major_plan 派生回填的副本 —— 同校同专业多行会重复计入、专业代码为空时还会
 * 插出重复行，2026 年实测虚增到 105887（真实 105658），已经降级成只读列并从名单 VO 里删掉。
 * 本 VO 的四个计划列是直接对 enrollment_major_plan.plan_count 按 (年度, 院校, 考试专业类别)
 * 求和得到的权威聚合值，两者语义完全不同，因此单独建一个 VO，避免再被误读成名单表的副本列。
 * </p>
 * <p>
 * 与 GetEnrollmentSchoolMajorPlanRowResp（接口「按院校 / 按专业查计划行」）的差别：那边一行只承载
 * 一种计划类型（planType + planCount），本 VO 把普通 / 退役士兵 / 建档立卡压成同一行的三列。
 * </p>
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "专业招生计划查询响应（三类计划合并成一行）")
public class GetEnrollmentMajorPlanPageResp {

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

    @Schema(description = "专业名称（已剥离「(学制三年)」这类括注）")
    private String majorName;

    @Schema(description = "学制原文（如 3），前端拼「年」展示")
    private String durationYears;

    @Schema(description = "普通计划招生人数（plan_type = normal 求和）")
    private Integer normalPlan;

    @Schema(description = "退役大学生士兵计划招生人数（plan_type = veteran 求和）")
    private Integer veteranPlan;

    @Schema(description = "建档立卡计划招生人数（plan_type = poverty 求和）")
    private Integer povertyPlan;

    @Schema(description = "合计招生人数（三类计划求和，含其他计划类型）")
    private Integer totalPlan;

    @Schema(description = "学费（元/年）")
    private String tuitionFee;

    @Schema(description = "住宿费（元/年）")
    private String accommodationFee;

    @Schema(description = "办学地点（来自计划表地址列）")
    private String studyLocation;

    @Schema(description = "备注")
    private String remark;
}
