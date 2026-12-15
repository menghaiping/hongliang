package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 10:19
 */
@Schema(description = "提交答卷请求参数")
@Data
public class SubmitSurveyVoteReq extends BaseRequest {
    private static final long serialVersionUID = -8880245094913542542L;
    @Schema(description = "客户调研问卷编码")
    private String surveyVoteCustomerCode;
    @Schema(description = "是否提交", requiredMode = Schema.RequiredMode.REQUIRED)
    private String isSubmit;
    @Schema(description = "答题用时")
    private Long userTime;
    @Schema(description = "子题目")
    private List<SubmitSurveyVoteSubTitleReq> submitSurveyVoteSubTitleReqList;
}
