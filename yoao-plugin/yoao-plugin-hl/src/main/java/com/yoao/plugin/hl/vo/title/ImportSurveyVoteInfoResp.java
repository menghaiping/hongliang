package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/15 11:27
 */
@Schema(description = "调研问卷导入明细信息")
@Data
public class ImportSurveyVoteInfoResp {

    @Schema(description = "行号")
    private Integer rowNum;

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题型-字典值")
    private String titleType;

    @Schema(description = "题型")
    private String titleTypeName;

    @Schema(description = "所属页码")
    private Integer pageNum;

    @Schema(description = "是否必答--字典值")
    private String requiredAnswer;

    @Schema(description = "是否必答")
    private String requiredAnswerName;

    @Schema(description = "投票题类型--字典值")
    private String calculateType;

    @Schema(description = "投票题类型")
    private String calculateTypeName;

    @Schema(description = "投票题每行选项数")
    private Integer lineOptionsNum;

    @Schema(description = "投票题至多选")
    private Integer titleOptionNum;

    @Schema(description = "问题答题区--字典值")
    private String lineText;

    @Schema(description = "问题答题区")
    private String lineTextName;

    @Schema(description = "问题提示语")
    private String prompt;

    @Schema(description = "是否设置提示语")
    private String isSetPrompt;

    @Schema(description = "答题方式")
    private String answerWay;

    @Schema(description = "错误信息")
    private List<String> errorInfo;
}