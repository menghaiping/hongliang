package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/21 13:38
 */
@Schema(description = "调研问卷矩阵信息")
@Data
public class SurveyVoteMatrixResp {
    @Schema(description = "矩阵问题")
    private String matrixQuestion;
    @Schema(description = "矩阵排序")
    private Integer matrixSort;
    @Schema(description = "子问题")
    private List<SurveyVoteSubQuestionResp> surveyVoteSubQuestionRespList;
}
