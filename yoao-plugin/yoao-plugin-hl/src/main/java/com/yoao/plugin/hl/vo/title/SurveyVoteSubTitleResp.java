package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/21 14:02
 */
@Schema(description = "调研问卷子标题信息")
@Data
public class SurveyVoteSubTitleResp {
    @Schema(description = "子问题")
    private SurveyVoteSubQuestionResp surveyVoteSubQuestionResp;
    @Schema(description = "矩阵设置")
    private SurveyVoteMatrixResp surveyVoteMatrixResp;
}
