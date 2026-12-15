package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 专业竞争热度统计表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_major_competition_heat")
@Schema(description = "专业竞争热度统计表")
public class EnrollmentMajorCompetitionHeatEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "专科专业代码")
    @TableField(value = "junior_code")
    private String juniorCode;

    @Schema(description = "专科专业名称")
    @TableField(value = "junior_name")
    private String juniorName;

    @Schema(description = "本科专业代码")
    @TableField(value = "major_code")
    private String majorCode;

    @Schema(description = "本科专业名称")
    @TableField(value = "major_name")
    private String majorName;

    @Schema(description = "年份")
    @TableField(value = "year")
    private Integer year;

    @Schema(description = "关注度（查询次数）")
    @TableField(value = "attention_count")
    private Integer attentionCount;

    @Schema(description = "竞争热度等级（1-低，2-中，3-高，4-极高）")
    @TableField(value = "heat_level")
    private Integer heatLevel;

    @Schema(description = "竞争热度描述（冷门、一般、热门、极热）")
    @TableField(value = "heat_description")
    private String heatDescription;

    @Schema(description = "招生计划人数")
    @TableField(value = "plan_count")
    private Integer planCount;

    @Schema(description = "报考人数")
    @TableField(value = "applicant_count")
    private Integer applicantCount;

    @Schema(description = "报录比（报考人数/招生计划）")
    @TableField(value = "admission_ratio")
    private Double admissionRatio;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;
}
