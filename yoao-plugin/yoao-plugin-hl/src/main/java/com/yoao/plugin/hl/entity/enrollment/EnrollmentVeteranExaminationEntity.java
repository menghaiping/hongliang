package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 退役士兵考查信息表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_veteran_examination")
@Schema(description = "退役士兵考查信息表")
public class EnrollmentVeteranExaminationEntity extends BaseEntity {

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

    @Schema(description = "考查类别")
    @TableField(value = "examination_category")
    private String examinationCategory;

    @Schema(description = "考查类别代码")
    @TableField(value = "examination_category_code")
    private String examinationCategoryCode;

    @Schema(description = "招生计划人数")
    @TableField(value = "plan_count")
    private Integer planCount;

    @Schema(description = "学制")
    @TableField(value = "duration_years")
    private String durationYears;

    @Schema(description = "学费（元/年）")
    @TableField(value = "tuition_fee")
    private String tuitionFee;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    @Schema(description = "年份")
    @TableField(value = "year")
    private Integer year;
}
