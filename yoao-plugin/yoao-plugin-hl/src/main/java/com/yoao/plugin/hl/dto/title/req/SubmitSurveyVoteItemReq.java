package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 10:23
 */
@Schema(description = "提交内容")
@Data
public class SubmitSurveyVoteItemReq {

    @Schema(description = "客户答案(内容、选项code)")
    private String customerAnswer;

    @Schema(description = "填空内容")
    private String fillContent;
}
