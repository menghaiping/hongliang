package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/17 14:44
 */

import com.yoao.plugin.hl.dto.title.req.AnswerInfo;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-17 14:44
 **/
@Schema(description = "课中作业题目统计（试卷、问卷） 请求参数")
@Data
public class TestPaperTitleStatisticsResp implements Serializable {
    private static final long serialVersionUID = -3118268693617251386L;
    @Schema(description = "题目分值")
    private Integer titleScore;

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
    private List<TestTitleOptionsInfo> options;

    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysisInfo;

    @Schema(description = "答案")
    private List<AnswerInfo> answers;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "可选数量")
    private Integer voteOptionNum;

    @Schema(description = "答案导入模版")
    private String titleExcelUrl;

    @Schema(description = "答案导入模版名称")
    private String titleExcelName;
}
