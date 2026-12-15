package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 考生分数排名查询响应
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Data
@Schema(description = "考生分数排名查询响应")
public class ScoreRankingResultResp {

    @Schema(description = "考生分数")
    private Integer score;

    @Schema(description = "全省排名")
    private Integer provinceRank;

    @Schema(description = "累计人数（该分数及以上总人数）")
    private Integer cumulativeCount;

    @Schema(description = "本分数段人数")
    private Integer segmentCount;

    @Schema(description = "可报考的院校列表")
    private List<SchoolAdmissionInfo> schoolList;

    @Data
    @Schema(description = "院校录取信息")
    public static class SchoolAdmissionInfo {

        @Schema(description = "院校代码")
        private String schoolCode;

        @Schema(description = "院校名称")
        private String schoolName;

        @Schema(description = "院校类别（公办/民办）")
        private String schoolType;

        @Schema(description = "专业名称")
        private String majorName;

        @Schema(description = "最低录取分数")
        private Integer minScore;

        @Schema(description = "最高录取分数")
        private Integer maxScore;

        @Schema(description = "平均录取分数")
        private Integer avgScore;
    }
}
