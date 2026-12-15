package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * <p>
 * 分专业招生计划表（招生年度 × 院校 × 考试专业类别）
 * </p>
 * <p>
 * 粒度说明：本表一行 = 某年某院校某考试专业类别的计划，来源于官方招生计划 PDF。
 * 与 enrollment_school_major（院校 × 国标专业）粒度不同，一个类别代号对应多个国标专业，
 * 因此计划数、学费、住宿费只能落在本表，不能回填到 enrollment_school_major。
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_major_plan")
@Schema(description = "分专业招生计划表")
public class EnrollmentMajorPlanEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "招生年度")
    @TableField(value = "data_year")
    private Integer dataYear;

    @Schema(description = "计划类型（normal-普通，veteran-退役士兵，poverty-建档立卡专项）")
    @TableField(value = "plan_type")
    private String planType;

    @Schema(description = "河南省招生院校代号（如 6156），与教育部院校代码不是同一套")
    @TableField(value = "recruit_code")
    private String recruitCode;

    @Schema(description = "教育部院校代码，按校名匹配，可为空")
    @TableField(value = "school_code")
    private String schoolCode;

    @Schema(description = "院校名称")
    @TableField(value = "school_name")
    private String schoolName;

    @Schema(description = "院校类别（公办/民办）")
    @TableField(value = "school_type")
    private String schoolType;

    @Schema(description = "考试专业类别代号（如 01/N6），非国标专业代码")
    @TableField(value = "exam_category_code")
    private String examCategoryCode;

    @Schema(description = "本科专业名称")
    @TableField(value = "major_name")
    private String majorName;

    @Schema(description = "招生计划数")
    @TableField(value = "plan_count")
    private Integer planCount;

    @Schema(description = "学制原文（如：2、3）")
    @TableField(value = "duration_years")
    private String durationYears;

    @Schema(description = "学费（元/年）")
    @TableField(value = "tuition_per_year")
    private BigDecimal tuitionPerYear;

    @Schema(description = "最低住宿费（元/年）")
    @TableField(value = "min_accommodation_per_year")
    private BigDecimal minAccommodationPerYear;

    @Schema(description = "学费原文（保留不可转数值写法的表述）")
    @TableField(value = "tuition_text")
    private String tuitionText;

    @Schema(description = "住宿费原文")
    @TableField(value = "accommodation_text")
    private String accommodationText;

    @Schema(description = "通信地址/就读地点")
    @TableField(value = "address")
    private String address;

    @Schema(description = "联系电话")
    @TableField(value = "phone")
    private String phone;

    @Schema(description = "院校招生网地址")
    @TableField(value = "website")
    private String website;

    @Schema(description = "备注（其他说明）")
    @TableField(value = "remark")
    private String remark;

    @Schema(description = "溯源文档ID")
    @TableField(value = "source_document_id")
    private Long sourceDocumentId;

    @Schema(description = "溯源页码")
    @TableField(value = "source_page")
    private Integer sourcePage;

    @Schema(description = "溯源行号")
    @TableField(value = "source_row")
    private Integer sourceRow;

    @Schema(description = "解析器版本")
    @TableField(value = "parser_version")
    private String parserVersion;

    @Schema(description = "是否人工编辑（0-否，1-是，人工改过的行重跑 ETL 不覆盖）")
    @TableField(value = "is_manual_edited")
    private Integer isManualEdited;
}
