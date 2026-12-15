package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-25 09:35
 **/
@Schema(description = "题目统计返回参数")
@Data
public class TitleStatisticsInfo {
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "题目版本号")
    private String titleVersionsCode;

    @Schema(description = "题干名称")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "解析")
    private TitleStemAndAnalysisInfo analysis;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "选项信息")
    private List<OptionInfo> optionInfoList;

    @Schema(description = "正确率")
    private Integer accuracy;

    @Schema(description = "答案")
    private List<AnswerSortInfo> answerSortInfos;

    @Schema(description = "答案导入模版")
    private String titleExcelUrl;

    @Schema(description = "客户答案图片")
    private List<List> customerAnswerImgList;
}
