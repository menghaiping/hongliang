package com.yoao.plugin.hl.vo.title;
import com.yoao.plugin.hl.dto.title.req.AnswerInfo;
import com.yoao.plugin.hl.dto.title.req.OptionsInfo;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 17:39
 **/
@Schema(description = "选择题目---批量添加返回参数")
@Data
public class TitleInfoResp implements Serializable {
    private static final long serialVersionUID = -4502606785805106826L;
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "选项")
    private List<OptionsInfo> options;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "答案")
    private List<AnswerInfo> answers;

    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysisInfo;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "版本号")
    private String titleVersionsCode;

    @Schema(description = "答案导入模版")
    private String titleExcelUrl;

    @Schema(description = "答案导入模版名称")
    private String titleExcelName;

    @Schema(description = "可选数量")
    private Integer voteOptionNum;

    @Schema(description = "填空题类型,父：117540117440718888379703")
    private String fillTitleType;

}
