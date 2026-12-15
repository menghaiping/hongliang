package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/14 14:15
 */
@Schema(description = "调研问卷矩阵明细")
@Data
public class SurveyVoteMatrixReq {
    @Schema(description = "矩阵问题")
    private String matrixQuestion;
    @Schema(description = "矩阵排序")
    private Integer matrixSort;
    @Schema(description = "子问题")
    private List<SurveyVoteSubQuestionReq> surveyVoteSubQuestionReqList;
}
