package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 院校招生专业查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "院校招生专业查询响应")
public class GetEnrollmentSchoolMajorPageResp {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "院校代码")
    private String schoolCode;

    @Schema(description = "院校名称")
    private String schoolName;

    @Schema(description = "院校类别（公办/民办）")
    private String schoolType;

    @Schema(description = "专业代码")
    private String majorCode;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "学制（如：2年制）")
    private String durationYears;

    @Schema(description = "是否师范类（0-否，1-是）")
    private Integer isNormal;

    @Schema(description = "是否艺术类（0-否，1-是）")
    private Integer isArt;

    // 招生计划数不在这里返回：权威表是 enrollment_major_plan（年度×院校×考试类别×计划类型），
    // 请走 majorPlan 相关接口；本表只填计划数的派生副本，按专业拆开后无法还原类别级口径。

    @Schema(description = "学费（元/年）")
    private String tuitionFee;

    @Schema(description = "住宿费（元/年）")
    private String accommodationFee;

    @Schema(description = "就读地（所在城市，如：郑州），来自招生院校字典，门户页「就读地」列")
    private String location;

    @Schema(description = "办学地点")
    private String studyLocation;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "年份")
    private Integer year;
}
