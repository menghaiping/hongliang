package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 省控分数线查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "省控分数线查询响应")
public class GetScoreLinePageResp {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "本科专业代号")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "年份")
    private Integer year;

    @Schema(description = "省控分数线")
    private Integer scoreLine;
}
