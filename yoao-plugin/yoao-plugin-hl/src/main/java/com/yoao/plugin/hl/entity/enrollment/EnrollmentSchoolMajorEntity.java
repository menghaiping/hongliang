package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 院校招生专业表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_school_major")
@Schema(description = "院校招生专业表")
public class EnrollmentSchoolMajorEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "院校代码")
    @TableField(value = "school_code")
    private String schoolCode;

    @Schema(description = "院校名称")
    @TableField(value = "school_name")
    private String schoolName;

    @Schema(description = "院校类别（公办/民办）")
    @TableField(value = "school_type")
    private String schoolType;

    @Schema(description = "专业代码")
    @TableField(value = "major_code")
    private String majorCode;

    @Schema(description = "专业名称")
    @TableField(value = "major_name")
    private String majorName;

    @Schema(description = "学制（如：2年制）")
    @TableField(value = "duration_years")
    private String durationYears;

    @Schema(description = "是否师范类（0-否，1-是）")
    @TableField(value = "is_normal")
    private Integer isNormal;

    @Schema(description = "是否艺术类（0-否，1-是）")
    @TableField(value = "is_art")
    private Integer isArt;

    /*
        下面四列是 ETL 从 enrollment_major_plan（年度×院校×考试类别×计划类型）派生回填的副本，
        只作只读展示。权威计划数在 enrollment_major_plan，这里查询一律不读（见 Mapper 的
        getSchoolMajorPage / getSchoolMajorSummary），写入也不允许：insertStrategy/updateStrategy
        置为 NEVER，新增、修改接口即使传了值也不会落库，避免后台手改造成两表口径不一致。
     */

    @Schema(description = "普通计划招生人数（派生只读，勿写）")
    @TableField(value = "normal_plan", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Integer normalPlan;

    @Schema(description = "退役大学生士兵计划招生人数（派生只读，勿写）")
    @TableField(value = "veteran_plan", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Integer veteranPlan;

    @Schema(description = "建档立卡计划招生人数（派生只读，勿写）")
    @TableField(value = "poverty_plan", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Integer povertyPlan;

    @Schema(description = "合计招生人数（派生只读，勿写）")
    @TableField(value = "total_plan", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Integer totalPlan;

    @Schema(description = "学费（元/年）")
    @TableField(value = "tuition_fee")
    private String tuitionFee;

    @Schema(description = "住宿费（元/年）")
    @TableField(value = "accommodation_fee")
    private String accommodationFee;

    @Schema(description = "办学地点")
    @TableField(value = "study_location")
    private String studyLocation;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    @Schema(description = "年份")
    @TableField(value = "year")
    private Integer year;
}
