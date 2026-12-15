package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/14 14:29
 */
@Schema(description = "页码信息")
@Data
public class SurveyVotePageInfoReq {
    @Schema(description = "说明")
    private String explain;
    @Schema(description = "页码序号")
    private Integer pageSort;
    @Schema(description = "子题目")
    private List<SurveyVoteSubTitleReq> surveyVoteSubTitleReqs;
}
