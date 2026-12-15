package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.AnswerInfo;
import com.yoao.plugin.hl.dto.title.req.OptionsInfo;
import com.yoao.plugin.hl.dto.title.req.TagInfo;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-19 14:47
 **/
@Schema(description = "题目详情返回参数")
@Data
public class GetTitleInfoResp {
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题目版本号")
    private String titleVersionsCode;

    @Schema(description = "题干")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "题型 字典值")
    private String titleType;

    @Schema(description = "题型")
    private String titleTypeName;

    @Schema(description = "选项")
    private List<OptionsInfo> options;

    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysisInfo;

    @Schema(description = "答案")
    private List<AnswerInfo> answers;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "标签")
    private List<TagInfo> tags;

    @Schema(description = "答案导入模版")
    private String titleExcelUrl;

    @Schema(description = "答案导入模版名称")
    private String titleExcelName;

    @Schema(description = "填空题类型")
    private String fillTitleType;

}
