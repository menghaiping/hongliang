package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/21 17:39
 */
@Data
@Schema(description = "问卷子标题")
public class SurveyVoteSubTitleReq {
    @Schema(description = "矩阵设置,如果有矩阵就传")
    private SurveyVoteMatrixReq surveyVoteMatrixReq;
    @Schema(description = "子问题,如果没有矩阵就传")
    private SurveyVoteSubQuestionReq surveyVoteSubQuestionReq;
}
