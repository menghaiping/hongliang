package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 专科专业竞争热度看板响应（对标参考站「XXX对照专业关注热度 / XXX对照专业招生计划」两张图）
 * </p>
 * <p>
 * 数据来源：
 * <ul>
 *   <li>对照专业清单：enrollment_junior_major_mapping（按最新年度，去重后即为图上每条）</li>
 *   <li>关注热度：enrollment_major_attention_daily（按日采样，按时间窗汇总）</li>
 *   <li>招生计划：enrollment_major_plan（按 planYear 汇总 plan_count，分公办 / 民办）</li>
 * </ul>
 * 热度采样数据由采集任务按日写入，表没数据时 heatList 里各专业值为 0、hasHeatData 为 false，
 * 前端据此决定是画空图还是提示「暂无采样数据」。
 * </p>
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "专科专业竞争热度看板响应")
public class GetJuniorHeatBoardResp {

    @Schema(description = "专科专业名称，回显页面标题")
    private String juniorName;

    @Schema(description = "对照表年度（取 enrollment_junior_major_mapping 最新年度）")
    private Integer mappingYear;

    @Schema(description = "时间窗类型：week / month / quarter")
    private String rangeType;

    @Schema(description = "时间窗起始日（含），格式 yyyy-MM-dd")
    private String rangeStartDate;

    @Schema(description = "时间窗结束日（含），格式 yyyy-MM-dd")
    private String rangeEndDate;

    @Schema(description = "窗口内实际有采样数据的最早日期；无数据时为 null")
    private String collectStartDate;

    @Schema(description = "窗口内实际有采样数据的最晚日期；无数据时为 null")
    private String collectEndDate;

    @Schema(description = "窗口内采样样本容量（汇总行 sample_total 之和）；无数据时为 0")
    private Integer sampleCount;

    @Schema(description = "对照专业关注热度，按热度降序；无采样数据时各专业值为 0")
    private List<HeatItem> heatList;

    @Schema(description = "招生计划年度，回显页面「计划年度」")
    private Integer planYear;

    @Schema(description = "对照专业招生计划，按计划合计降序")
    private List<PlanItem> planList;

    @Schema(description = "窗口内是否有任何热度采样数据，前端据此决定图表空态")
    private Boolean hasHeatData;

    @Schema(description = "该专科专业是否有对照专业（false 说明专科专业名没匹配上）")
    private Boolean hasData;

    @Schema(description = "单个对照专业的关注热度")
    @Data
    public static class HeatItem {

        @Schema(description = "本科专业代码")
        private String majorCode;

        @Schema(description = "本科专业名称，图表纵轴标签")
        private String majorName;

        @Schema(description = "时间窗内关注次数")
        private Integer attentionCount;
    }

    @Schema(description = "单个对照专业的招生计划")
    @Data
    public static class PlanItem {

        @Schema(description = "本科专业代码")
        private String majorCode;

        @Schema(description = "本科专业名称，图表纵轴标签")
        private String majorName;

        @Schema(description = "公办院校计划数（绿色条）")
        private Integer publicPlan;

        @Schema(description = "民办院校计划数（橙色条）")
        private Integer privatePlan;

        @Schema(description = "公办 + 民办合计")
        private Integer totalPlan;
    }
}
