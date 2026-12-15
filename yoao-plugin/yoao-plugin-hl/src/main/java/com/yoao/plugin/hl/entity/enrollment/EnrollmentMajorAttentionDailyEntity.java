package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * <p>
 * 专业关注热度日采样表（全站本科专业查询次数的事实源）
 * </p>
 * <p>
 * 两种行靠 major_name 是否为空区分：
 * <ul>
 *   <li>专业行：major_name 非空，attention_count = 当日该专业被查询次数</li>
 *   <li>汇总行：major_name 为空，sample_total = 当日查询总次数</li>
 * </ul>
 * data_year 存招生年度，用于与 enrollment_major_competition_heat.year 对齐。
 * </p>
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_major_attention_daily")
@Schema(description = "专业关注热度日采样表")
public class EnrollmentMajorAttentionDailyEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "采样日期（自然日）")
    @TableField(value = "stat_date")
    private LocalDate statDate;

    @Schema(description = "所属招生年度")
    @TableField(value = "data_year")
    private Integer dataYear;

    @Schema(description = "本科专业代码；汇总行为空")
    @TableField(value = "major_code")
    private String majorCode;

    @Schema(description = "本科专业名称（已归一）；为空表示当天汇总行")
    @TableField(value = "major_name")
    private String majorName;

    @Schema(description = "当日查询次数（专业行使用）")
    @TableField(value = "attention_count")
    private Integer attentionCount;

    @Schema(description = "当日查询总次数（汇总行使用）")
    @TableField(value = "sample_total")
    private Integer sampleTotal;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;
}
