package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 17:08
 **/
@Schema(description = "修改试题请求参数")
@Data
public class UpdateTitleReq extends BaseRequest {
    private static final long serialVersionUID = -2950702248738828558L;
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "题型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleType;

    @Schema(description = "标签")
    private List<String> tags;

    @Schema(description = "选项（单选、多选、判断）")
    private List<AddTitleOptionsInfo> options;

    @Schema(description = "答案，(仅仅用于填空，问答)")
    private List<AnswerInfo> answers;

    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysisInfo;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "答案导入模版")
    private String titleExcelUrl;

    @Schema(description = "题目答案导入模版名称")
    private String titleExcelName;

    @Schema(description = "推荐学习-手动")
    private List<RecommendStudyReq> recommendStudyReqs;

    @Schema(description = "智能推荐学习数量")
    private Integer smartRecommendStudyNum;

    @Schema(description = "填空题类型,仅填空题可传,父：117540117440718888379703")
    private String fillTitleType;

    @Schema(description = "交换体")
    private List<String> exchangeContent;

    @Schema(description = "答案是否固定，仅限常规填空题")
    private String answerIsFixation;

    @Schema(description = "得分标准")
    private Integer scoreStandard;

    @Schema(description = "归属分组")
    private String belongGroup;
}
