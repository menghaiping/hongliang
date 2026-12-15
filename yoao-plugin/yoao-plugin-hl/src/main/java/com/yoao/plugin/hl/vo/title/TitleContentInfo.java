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
 * @create: 2023-12-21 09:26
 **/
@Schema(description = "试卷详情返回参数")
@Data
public class TitleContentInfo implements Serializable {
    private static final long serialVersionUID = 6059133761088777100L;
    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "选项")
    private List<OptionsInfo> options;

    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysisInfo;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "答案")
    private List<AnswerInfo> answers;

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "版本号")
    private String titleVersionsCode;

    @Schema(description = "答案导入模版")
    private String titleExcelUrl;

    @Schema(description = "答案导入模版名称")
    private String titleExcelName;

    @Schema(description = "填空题类型")
    private String fillTitleType;
}
