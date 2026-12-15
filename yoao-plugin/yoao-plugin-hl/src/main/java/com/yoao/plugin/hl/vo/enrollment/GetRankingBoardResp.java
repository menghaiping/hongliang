package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 一分一段排名表响应（对标参考站「河南普通专升本一分一段排名查询」页面）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "一分一段排名表响应")
public class GetRankingBoardResp {

    @Schema(description = "归一后的专业基名")
    private String majorName;

    @Schema(description = "专业代码（一分一段表里的招考类别码，如 51）")
    private String majorCode;

    @Schema(description = "分数段所属年度")
    private Integer year;

    @Schema(description = "可选年度（下拉框用），倒序")
    private List<Integer> years;

    @Schema(description = "命中的专业名称集合，用于页面「*本专业存在多个名称，显示结果已经包含：…」提示")
    private List<String> matchedMajorNames;

    @Schema(description = "最高分（表内最高分那一段）")
    private Integer maxScore;

    @Schema(description = "最低分（表内最低分那一段）")
    private Integer minScore;

    @Schema(description = "该专业累计考生人数（最低分那一段的累计人数）")
    private Integer totalCandidates;

    @Schema(description = "公办计划数（普通计划 + 建档立卡计划，不含退役士兵免试）")
    private Integer planPublic;

    @Schema(description = "民办计划数（普通计划 + 建档立卡计划，不含退役士兵免试）")
    private Integer planPrivate;

    @Schema(description = "院校性质未定的计划数（院校字典里查不到公办/民办时归这里，仍计入计划合计）")
    private Integer planUnknown;

    @Schema(description = "计划合计，即「公办 + 民办」的分界值")
    private Integer planTotal;

    @Schema(description = "计划所属年度")
    private Integer planYear;

    @Schema(description = "计划数据是否可用；为 false 时页面不应渲染「计划范围」列")
    private Boolean hasPlan;

    @Schema(description = "实际录取情况所属年度（与分数段同年）")
    private Integer admissionYear;

    @Schema(description = "是否有院校录取分数；为 false（如 2026 年整年未入库）时页面应隐藏「实际录取情况」列")
    private Boolean hasAdmissionScore;

    @Schema(description = "分数段明细，按分数降序")
    private List<ScoreRow> rows;

    @Data
    @Schema(description = "单个分数段")
    public static class ScoreRow {

        @Schema(description = "分数")
        private Integer score;

        @Schema(description = "累计人数（该分数及以上总人数）")
        private Integer cumulativeCount;

        @Schema(description = "本分数段人数")
        private Integer segmentCount;

        @Schema(description = "计划范围：public=公办，private=民办，out_of_plan=计划外，unknown=计划数缺失")
        private String planScope;

        @Schema(description = "计划范围展示名：公办 / 民办 / 计划外")
        private String planScopeName;

        @Schema(description = "是否为计划数边界行：true 表示这一行的累计人数是计划数（公办计划数 / 计划合计），"
                + "而不是真实的考生累计人数，用于在表格里标出「位次进入公办 / 进入计划内」的分界线")
        private Boolean boundary;

        @Schema(description = "「超此分可上」的院校（同分多所时按顺序排列）；无录取分数数据时为空数组")
        private List<AdmissionSchool> schools;
    }

    @Data
    @Schema(description = "该分数可录取的院校")
    public static class AdmissionSchool {

        @Schema(description = "院校名称")
        private String schoolName;

        @Schema(description = "院校性质：公办 / 民办")
        private String schoolType;

        @Schema(description = "计划类型：normal=普通，poverty=建档立卡，veteran=退役士兵")
        private String planType;

        @Schema(description = "计划类型展示名，非普通计划时页面用【】标注，如「建档立卡」")
        private String planTypeName;

        @Schema(description = "最低录取分数")
        private Integer minScore;

        @Schema(description = "最高录取分数")
        private Integer maxScore;
    }
}
