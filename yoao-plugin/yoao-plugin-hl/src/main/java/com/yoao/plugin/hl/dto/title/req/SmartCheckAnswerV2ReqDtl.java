package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author tdd
 * @data 2026/1/26 11:26
 */
@Data
@NoArgsConstructor
public class SmartCheckAnswerV2ReqDtl {
    @Schema(description = "答案")
    private String answer;
    @Schema(description = "排序")
    private Integer sort;

    public SmartCheckAnswerV2ReqDtl(String answer, Integer sort) {
        this.answer = answer;
        this.sort = sort;
    }
}
