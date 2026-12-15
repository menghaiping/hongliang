package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/1/26 11:23
 */
@Data
public class SmartCheckAnswerV2Req {
    @Schema(description = "题干")
    private String titleStemName;
    @Schema(description = "解析")
    private String analysis;
    @Schema(description = "答案")
    private List<SmartCheckAnswerV2ReqDtl> answerV2ReqDtlList;
    @Schema(description = "客户答案")
    private List<SmartCheckAnswerV2ReqDtl> customerAnswerV2ReqDtlList;
    @Schema(description = "版本编码")
    private String titleVersionsCode;
    @Schema(description = "核心关键词")
    private String kernelKeyword;
    @Schema(description = "题型")
    private String titleType;
    @Schema(description = "分值")
    private Integer score;

}
