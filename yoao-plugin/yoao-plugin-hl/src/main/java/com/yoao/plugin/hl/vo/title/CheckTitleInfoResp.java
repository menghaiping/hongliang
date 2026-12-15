package com.yoao.plugin.hl.vo.title;
import com.yoao.plugin.hl.dto.title.req.AnswerInfo;
import com.yoao.plugin.hl.dto.title.req.OptionsInfo;
import com.yoao.plugin.hl.dto.title.req.RecommendStudyReq;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 18:01
 **/
@Schema(description = "查看题目返回参数")
@Data
public class CheckTitleInfoResp implements Serializable {
    private static final long serialVersionUID = -8147001891426894624L;
    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "题型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleType;

    @Schema(description = "选项")
    private List<OptionsInfo> options;

    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysisInfo;

    @Schema(description = "答案")
    private List<AnswerInfo> answers;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "标签")
    private List<String> tagCodes;

    @Schema(description = "标签名称")
    private List<String> tagNames;

    @Schema(description = "答案导入模版")
    private String titleExcelUrl;

    @Schema(description = "答案导入模版名称")
    private String titleExcelName;

    @Schema(description = "推荐学习")
    private List<RecommendStudyReq> recommendStudyReqs;

    @Schema(description = "智能推荐学习数量")
    private Integer smartRecommendStudyNum;

    @Schema(description = "填空题类型")
    private String fillTitleType;

    @Schema(description = "交换体")
    private List<String> exchangeContentList;

    @Schema(description = "答案是否固定，仅限常规填空题")
    private String answerIsFixation;

    @Schema(description = "得分标准")
    private Integer scoreStandard;

    @Schema(description = "归属分组")
    private String belongGroup;
}
