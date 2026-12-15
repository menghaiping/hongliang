package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/14 14:32
 */
@Schema(description = "调研问卷子问题")
@Data
public class SurveyVoteSubQuestionReq {

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题目版本号")
    private String titleVersionsCode;

    @Schema(description = "题目排序")
    private Integer titleSort;

    @Schema(description = "核算类型，父：117787449180218888707161")
    private String calculateType;

    @Schema(description = "每行多少选项")
    private Integer lineOptionsNum;

    @Schema(description = "选项填空，目前版本直接写死 yes_no_no")
    private String optionFill;

    @Schema(description = "是否必答")
    private String requiredAnswer;

    @Schema(description = "题目选择数量")
    private Integer titleOptionNum;

    @Schema(description = "题目满分")
    private Long titleFullMark;

    @Schema(description = "文本行类型，父：117787471987278888648128")
    private String lineText;

    @Schema(description = "是否设置提示语")
    private String isSetPrompt;

    @Schema(description = "提示语")
    private String prompt;

    @Schema(description = "答题方式，多个用逗号隔开，父：117787477424468888963113")
    private String answerWay;

    @Schema(description = "选项")
    private List<SurveyVoteOptionReq> surveyVoteOptionReqList;
}
