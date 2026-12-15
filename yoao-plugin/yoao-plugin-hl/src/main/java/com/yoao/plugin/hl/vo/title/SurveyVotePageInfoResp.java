package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/21 13:37
 */
@Schema(description = "调研问卷页码信息")
@Data
public class SurveyVotePageInfoResp {
    @Schema(description = "说明")
    private String explain;
    @Schema(description = "页码序号")
    private Integer pageSort;
    @Schema(description = "子题目")
    private List<SurveyVoteSubTitleResp> surveyVoteSubTitleRespList;

}
