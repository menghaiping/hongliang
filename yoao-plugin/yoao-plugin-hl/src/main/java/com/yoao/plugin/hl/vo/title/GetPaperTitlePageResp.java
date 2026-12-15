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
 * @create: 2023-12-26 16:28
 **/
@Schema(description = "获取试卷试题列表-分页返回参数")
@Data
public class GetPaperTitlePageResp implements Serializable {
    private static final long serialVersionUID = 2519295140685001590L;
    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "题干名称")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "选项")
    private List<OptionsInfo> options;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "题目版本")
    private String titleVersionsCode;

    @Schema(description = "填空个数（仅用于填空题）")
    private Integer fillTitleNum;

    @Schema(description = "答案导入模版")
    private String titleExcelUrl;

    @Schema(description = "答案导入模版名称")
    private String titleExcelName;

    @Schema(description = "答案")
    private List<AnswerInfo> answers;
}
