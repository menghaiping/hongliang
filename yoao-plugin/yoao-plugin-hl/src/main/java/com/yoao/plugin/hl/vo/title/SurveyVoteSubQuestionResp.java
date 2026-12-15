package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.MaterialInfo;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/21 9:33
 */
@Schema(description = "调研问卷子问题")
@Data
public class SurveyVoteSubQuestionResp {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本号")
    private String titleVersionsCode;
    @Schema(description = "题目类型")
    private String titleType;
    @Schema(description = "题目排序")
    private Integer titleSort;
    @Schema(description = "核算类型，父：117787449180218888707161")
    private String calculateType;
    @Schema(description = "每行多少选项")
    private Integer lineOptionsNum;
    @Schema(description = "选项填空")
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
    @Schema(description = "答题方式，父：117787477424468888963113")
    private String answerWay;
    @Schema(description = "是否使用了AI")
    private String isUserAi;
    @Schema(description = "AI生成的内容")
    private String aiGeneratedContent;
    @Schema(description = "客户回答的内容,进同于‘问题’题型")
    private String customerAnswerContent;
    @Schema(description = "附件")
    private List<MaterialInfo> materialInfo;
    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;
    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysisInfo;
    @Schema(description = "核心关键词")
    private String kernelKeyword;
    @Schema(description = "选项")
    private List<SurveyVoteOptionResp> surveyVoteOptionRespList;
}
