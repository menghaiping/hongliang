package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/14 16:12
 */
@Schema(description = "调研问卷选项")
@Data
public class SurveyVoteOptionReq {
    @Schema(description = "选项编码")
    private String optionCode;
    @Schema(description = "分值")
    private Integer score;
    @Schema(description = "是否填空")
    private String isFill;
}
