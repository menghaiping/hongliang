package com.yoao.plugin.hl.vo.enrollment;

import lombok.Data;

/**
 * <p>
 * 一分一段排名表的中间行（Mapper 直出，Service 再组装成 {@link GetRankingBoardResp}）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
public final class RankingBoardRow {

    private RankingBoardRow() {
    }

    /**
     * 单个分数段
     */
    @Data
    public static class SegmentRow {

        /**
         * 分数
         */
        private Integer score;

        /**
         * 本分数段人数
         */
        private Integer segmentCount;

        /**
         * 累计人数（该分数及以上总人数）
         */
        private Integer cumulativeCount;

        /**
         * 专业名称（同一招考类别下可能有多个名称，靠它汇总成「已包含：A、B」的提示）
         */
        private String majorName;
    }

    /**
     * 招生计划汇总（按院校性质）
     */
    @Data
    public static class PlanSummaryRow {

        /**
         * 院校性质：public / private / unknown
         */
        private String schoolType;

        /**
         * 普通计划数
         */
        private Integer normalPlan;

        /**
         * 建档立卡计划数
         */
        private Integer povertyPlan;
    }

    /**
     * 院校录取分数行
     */
    @Data
    public static class AdmissionScoreRow {

        private String schoolCode;

        private String schoolName;

        /**
         * 院校性质：公办 / 民办
         */
        private String schoolType;

        /**
         * 专业名称，可能带「（建档立卡）」「（退役士兵）」后缀
         */
        private String majorName;

        private Integer minScore;

        private Integer maxScore;
    }
}
