package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 省控分数线折线图响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "省控分数线折线图响应")
public class ScoreLineChartResp {

    @Schema(description = "本科专业代码")
    private String majorCode;

    @Schema(description = "本科专业名称")
    private String majorName;

    @Schema(description = "折线图数据点列表")
    private List<ScoreLinePoint> chartData;

    @Schema(description = "备注说明")
    private String remark;

    @Data
    @Schema(description = "折线图数据点")
    public static class ScoreLinePoint {

        @Schema(description = "年份")
        private Integer year;

        @Schema(description = "省控分数线")
        private Integer scoreLine;
    }
}
