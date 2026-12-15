package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-04 16:09
 **/
@Schema(description = "批量导入新增题目返回参数")
@Data
public class ImportAddTitleResp {

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "题型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleTypeName;

    @Schema(description = "题型 字典值")
    private String titleType;

    @Schema(description = "答案是否固定，仅限常规填空题")
    private String answerIsFixation;

    @Schema(description = "选项")
    private List<AddOptionsInfo> options;

    @Schema(description = "答案")
    private List<String> answers;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "关键字")
    private String kernelKeyword;

    @Schema(description = "错误信息")
    private List<String> errorInfo;

    @Schema(description = "填空题类型,仅填空题可传,父：117540117440718888379703")
    private String fillTitleType;

    @Schema(description = "得分标准")
    private Integer scoreStandard;

    @Schema(description = "归属分组-字典值")
    private String belongGroup;

    @Schema(description = "归属分组")
    private String belongGroupName;
}
