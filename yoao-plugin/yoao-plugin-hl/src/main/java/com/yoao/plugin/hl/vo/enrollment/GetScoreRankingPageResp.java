package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 一分一段排名查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "一分一段排名查询响应")
public class GetScoreRankingPageResp {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "本科专业代码")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "年份")
    private Integer year;

    @Schema(description = "分数")
    private Integer score;

    @Schema(description = "本分数段人数")
    private Integer segmentCount;

    @Schema(description = "累计人数（该分数及以上总人数）")
    private Integer cumulativeCount;

    @Schema(description = "全省排名（该分数的最低排名）")
    private Integer provinceRank;

    @Schema(description = "备注")
    private String remark;
}
