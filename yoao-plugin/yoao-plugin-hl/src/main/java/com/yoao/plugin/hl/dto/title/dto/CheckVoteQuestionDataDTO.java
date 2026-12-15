package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-29 17:40
 **/
@Schema(description = "产看问卷问题详情返回参数")
@Data
public class CheckVoteQuestionDataDTO implements Serializable {
    private static final long serialVersionUID = 5898914788939165299L;
    @Schema(description = "客户code")
    private String customerCode;
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
    @Schema(description = "答案")
    private String answer;
    @Schema(description = "流程图的字")
    private String flowText;
    @Schema(description = "流程图的图")
    private String flowImg;
    @Schema(description = "导入客户答案")
    private String customerExcelUrl;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "题目编码")
    private String titleCode;
//    @Schema(description = "附件")
//    private String annexUrl;
}
