package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 省控分数线逐年趋势响应（门户页「省控最低录取分数线查询」）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "省控分数线逐年趋势响应")
public class GetScoreLineTrendResp {

    @Schema(description = "回显的专业基名：去掉「（含XXX）」别名括注与空格后的名称，与前端输入的「报考专业」对齐")
    private String majorName;

    @Schema(description = "本次命中的完整专业名（已去空格），供页面提示「本专业存在多个名称，显示结果已包含：…」")
    private List<String> matchedMajorNames;

    @Schema(description = "数据起始年度（最小年份），无数据时为 null")
    private Integer startYear;

    @Schema(description = "数据结束年度（最大年份），无数据时为 null")
    private Integer endYear;

    /**
     * 与 getChart 的 chartData 同一个结构，前端图表代码可直接复用
     */
    @Schema(description = "逐年分数，按年份倒序（最新在前）")
    private List<ScoreLineChartResp.ScoreLinePoint> chartData;

    @Schema(description = "该专业的累计被查询人次（跨年度汇总）")
    private Integer heat;
}
