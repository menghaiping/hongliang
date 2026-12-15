package com.yoao.plugin.hl.entity.enrollment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 一分一段排名统计表
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment_score_ranking")
@Schema(description = "一分一段排名统计表")
public class EnrollmentScoreRankingEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "本科专业代码")
    @TableField(value = "major_code")
    private String majorCode;

    @Schema(description = "本科专业名称")
    @TableField(value = "major_name")
    private String majorName;

    @Schema(description = "年份")
    @TableField(value = "year")
    private Integer year;

    @Schema(description = "分数")
    @TableField(value = "score")
    private Integer score;

    @Schema(description = "本分数段人数")
    @TableField(value = "segment_count")
    private Integer segmentCount;

    @Schema(description = "累计人数（该分数及以上总人数）")
    @TableField(value = "cumulative_count")
    private Integer cumulativeCount;

    @Schema(description = "全省排名（该分数的最低排名）")
    @TableField(value = "province_rank")
    private Integer provinceRank;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;
}
