package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.AnswerInfo;
import com.yoao.plugin.hl.dto.title.req.OptionsInfo;
import com.yoao.plugin.hl.dto.title.req.SubmitCustomerInfo;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-27 10:26
 **/
@Schema(description = "我的作答返回参数")
@Data
public class MyAnswerCardResp implements Serializable {
    private static final long serialVersionUID = 3417155481363131719L;
    @Schema(description = "得分")
    private Integer score;
    @Schema(description = "题目分值")
    private Integer titleScore;
    @Schema(description = "是否正确")
    private String isTrue;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目编码")
    private String titleVersionsCode;
    @Schema(description = "答案排序")
    private List<FillAnswerInfo> fillAnswerInfos;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "题型")
    private String titleType;
    @Schema(description = "题干名称")
    private TitleStemAndAnalysisInfo titleStemInfo;
    @Schema(description = "选项（单选、多选、判断）")
    private List<OptionsInfo> options;
    @Schema(description = "答案，(仅仅用于填空，问答)")
    private List<AnswerInfo> answers;
    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysisInfo;
    @Schema(description = "核心关键词")
    private String kernelKeyword;
    @Schema(description = "客户答案")
    private List<SubmitCustomerInfo> submitCustomerInfos;
    @Schema(description = "答案导入模版")
    private String titleExcelUrl;
    @Schema(description = "答案导入模版名称")
    private String titleExcelName;
    @Schema(description = "点评")
    private String comment;
}
