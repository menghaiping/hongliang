package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 历年省控分数线表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_score_line")
@Schema(description = "历年省控分数线表")
public class EnrollmentScoreLineEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "本科专业代号")
    @TableField(value = "major_code")
    private String majorCode;

    @Schema(description = "本科专业名称")
    @TableField(value = "major_name")
    private String majorName;

    @Schema(description = "年份")
    @TableField(value = "year")
    private Integer year;

    @Schema(description = "省控分数线")
    @TableField(value = "score_line")
    private Integer scoreLine;
}
