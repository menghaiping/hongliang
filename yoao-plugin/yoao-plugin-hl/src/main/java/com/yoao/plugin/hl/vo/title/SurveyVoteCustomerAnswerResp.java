package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 14:48
 */
@Schema(description = "客户答案返回参数")
@Data
public class SurveyVoteCustomerAnswerResp {
    @Schema(description = "客户答案")
    private String customerAnswer;
    @Schema(description = "填空内容")
    private String fillContent;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本号")
    private String titleVersionsCode;
}
