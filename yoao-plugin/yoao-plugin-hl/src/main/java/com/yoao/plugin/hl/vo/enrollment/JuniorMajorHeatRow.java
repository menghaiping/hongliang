package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 专科专业 → 对照本科专业 的关注热度中间行（Mapper 查询结果，Service 转为 HeatItem）
 * </p>
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "对照专业关注热度中间行")
public class JuniorMajorHeatRow {

    @Schema(description = "本科专业代码")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "时间窗内关注次数")
    private Integer attentionCount;
}
