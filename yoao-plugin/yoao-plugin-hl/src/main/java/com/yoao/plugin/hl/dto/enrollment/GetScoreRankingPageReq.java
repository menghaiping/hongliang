package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 一分一段排名查询请求
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "一分一段排名查询请求")
public class GetScoreRankingPageReq extends PageRequest {

    @Schema(description = "年份（如：2026）")
    private Integer year;

    @Schema(description = "本科专业名称（模糊查询）")
    private String majorName;

    @Schema(description = "本科专业代码（精确查询）")
    private String majorCode;

    @Schema(description = "考生分数（查询该分数的排名）")
    private Integer score;
}
