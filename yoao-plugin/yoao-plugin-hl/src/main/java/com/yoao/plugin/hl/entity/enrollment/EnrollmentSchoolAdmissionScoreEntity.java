package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 院校录取分数表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_school_admission_score")
@Schema(description = "院校录取分数表")
public class EnrollmentSchoolAdmissionScoreEntity extends BaseEntity {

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

    @Schema(description = "年份")
    @TableField(value = "year")
    private Integer year;

    @Schema(description = "录取最低分（总分）")
    @TableField(value = "min_score")
    private Integer minScore;

    @Schema(description = "录取最高分（总分）")
    @TableField(value = "max_score")
    private Integer maxScore;

    @Schema(description = "录取平均分（总分）")
    @TableField(value = "avg_score")
    private Integer avgScore;

    @Schema(description = "招生计划人数")
    @TableField(value = "plan_count")
    private Integer planCount;

    @Schema(description = "实际录取人数")
    @TableField(value = "admission_count")
    private Integer admissionCount;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;
}
