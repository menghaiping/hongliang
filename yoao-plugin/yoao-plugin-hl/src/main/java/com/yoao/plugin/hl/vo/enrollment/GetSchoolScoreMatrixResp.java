package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 院校录取分数矩阵响应（门户页「院校录取分数线查询」）
 * </p>
 * <p>
 * 页面是一张「院校 × 年度」的交叉表：行 = 院校（普通/建档立卡分行），列 = 年度，
 * 单元格可能是分数、也可能是「未招生」或「未公布」。故本响应不返回平铺记录，
 * 而是直接给出行列表 + 每行的年度单元格列表，前端不需要再自己 pivot。
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "院校录取分数矩阵响应")
public class GetSchoolScoreMatrixResp {

    @Schema(description = "回显的专业名（已去掉「（建档立卡）」等计划类型后缀，与前端输入的「报考专业」对齐）")
    private String majorName;

    @Schema(description = "本次命中的完整专业名（供页面提示「本专业存在多个名称，显示结果已包含：…」）")
    private List<String> matchedMajorNames;

    @Schema(description = "表格起始年度")
    private Integer startYear;

    @Schema(description = "表格结束年度")
    private Integer endYear;

    @Schema(description = "年度列，升序；前端按此顺序渲染表头")
    private List<Integer> years;

    @Schema(description = "本次参与合并的计划类型，如 [\"normal\",\"poverty\"]")
    private List<String> planTypes;

    @Schema(description = "计划类型勾选项，前端直接渲染复选框：普通计划 / 建档立卡（退役士兵默认不勾）")
    private List<PlanTypeOption> planTypeOptions;

    @Schema(description = "院校行，已按 公办优先 → 校名 → 计划类型 排序")
    private List<SchoolScoreRow> rows;

    @Schema(description = "省控线行（表头下方那行，每年一格；无数据年度 status = NOT_PUBLISHED）")
    private List<YearScore> controlLines;

    @Schema(description = "该专业累计被查询人次")
    private Integer heat;

    @Schema(description = "区间内完全没有录取数据的年度（如尚未采集的年度），前端可标注「数据补录中」")
    private List<Integer> emptyYears;

    /**
     * 计划类型勾选项
     */
    @Data
    @Schema(description = "计划类型勾选项")
    public static class PlanTypeOption {

        @Schema(description = "计划类型编码：normal/veteran/poverty")
        private String code;

        @Schema(description = "计划类型名称：普通计划/退役士兵/建档立卡")
        private String name;

        @Schema(description = "是否默认勾选")
        private Boolean checked;

        public PlanTypeOption() {
        }

        public PlanTypeOption(String code, String name, Boolean checked) {
            this.code = code;
            this.name = name;
            this.checked = checked;
        }
    }

    /**
     * 院校行：一所院校 × 一种计划类型
     */
    @Data
    @Schema(description = "院校行")
    public static class SchoolScoreRow {

        @Schema(description = "院校代码（可能为空）")
        private String schoolCode;

        @Schema(description = "院校名称（已用院校字典补全校名截断，如「商丘师范」→「商丘师范学院」）")
        private String schoolName;

        @Schema(description = "院校类别（公办/民办，已用院校字典补空值）")
        private String schoolType;

        @Schema(description = "计划类型编码：normal/veteran/poverty")
        private String planType;

        @Schema(description = "计划类型名称：普通计划/退役士兵/建档立卡")
        private String planTypeName;

        @Schema(description = "各年度单元格，顺序与 years 一致")
        private List<ScoreCell> scores;
    }

    /**
     * 年度单元格
     */
    @Data
    @Schema(description = "年度单元格")
    public static class ScoreCell {

        /** 已公布分数 */
        public static final String STATUS_SCORE = "SCORE";

        /** 该年度该院校该计划类型有招生，但分数未公布（页面显示 🕐） */
        public static final String STATUS_NOT_PUBLISHED = "NOT_PUBLISHED";

        /** 该年度该院校该计划类型未招生（页面显示 —） */
        public static final String STATUS_NOT_ENROLLED = "NOT_ENROLLED";

        @Schema(description = "年份")
        private Integer year;

        @Schema(description = "录取最低分；status 不为 SCORE 时为 null")
        private Integer minScore;

        @Schema(description = "状态：SCORE 已公布 / NOT_PUBLISHED 未公布 / NOT_ENROLLED 未招生")
        private String status;

        @Schema(description = "状态中文名，可直接展示")
        private String statusName;

        public ScoreCell() {
        }

        public ScoreCell(Integer year, Integer minScore, String status) {
            this.year = year;
            this.minScore = minScore;
            this.status = status;
            if (STATUS_SCORE.equals(status)) {
                this.statusName = String.valueOf(minScore);
            } else if (STATUS_NOT_PUBLISHED.equals(status)) {
                this.statusName = "未公布";
            } else {
                this.statusName = "未招生";
            }
        }
    }

    /**
     * 省控线年度值
     */
    @Data
    @Schema(description = "省控线年度值")
    public static class YearScore {

        @Schema(description = "年份")
        private Integer year;

        @Schema(description = "省控线分数；无数据时为 null")
        private Integer scoreLine;

        @Schema(description = "状态：SCORE 已公布 / NOT_PUBLISHED 未公布")
        private String status;

        public YearScore() {
        }

        public YearScore(Integer year, Integer scoreLine, String status) {
            this.year = year;
            this.scoreLine = scoreLine;
            this.status = status;
        }
    }
}
