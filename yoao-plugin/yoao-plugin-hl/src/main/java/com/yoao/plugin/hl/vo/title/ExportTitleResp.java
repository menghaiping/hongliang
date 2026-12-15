package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/11
 */
@Data
public class ExportTitleResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "创建时间", index = 0)
    @Schema(description = "创建时间")
    private String gmtCreate;

    @ExcelProperty(value = "创建人", index = 1)
    @Schema(description = "创建人")
    private String createBy;

    @ExcelProperty(value = "最近修改时间", index = 2)
    @Schema(description = "最近修改时间")
    private String gmtModified;

    @ExcelProperty(value = "最近修改人", index = 3)
    @Schema(description = "最近修改人")
    private String updateBy;

    @ExcelProperty(value = "归属分组", index = 4)
    @Schema(description = "归属分组")
    private String belongGroup;

    @ExcelProperty(value = "题目标签", index = 5)
    @Schema(description = "题目标签")
    private String tagNames;

    @ExcelProperty(value = "题目编码", index = 6)
    @Schema(description = "题目编码")
    private String titleCode;

    @ExcelProperty(value = "题型", index = 7)
    @Schema(description = "题型")
    private String titleType;

    @ExcelProperty(value = "题干", index = 8)
    @Schema(description = "题干")
    private String titleStem;

    @ExcelProperty(value = "答案", index = 9)
    @Schema(description = "答案")
    private String answer;

    @ExcelProperty(value = "选项A", index = 10)
    @Schema(description = "选项A")
    private String optionA;

    @ExcelProperty(value = "选项B", index = 11)
    @Schema(description = "选项B")
    private String optionB;

    @ExcelProperty(value = "选项C", index = 12)
    @Schema(description = "选项C")
    private String optionC;

    @ExcelProperty(value = "选项D", index = 13)
    @Schema(description = "选项D")
    private String optionD;

    @ExcelProperty(value = "选项E", index = 14)
    @Schema(description = "选项E")
    private String optionE;

    @ExcelProperty(value = "选项F", index = 15)
    @Schema(description = "选项F")
    private String optionF;

    @ExcelProperty(value = "选项G", index = 16)
    @Schema(description = "选项G")
    private String optionG;

    @ExcelProperty(value = "选项H", index = 17)
    @Schema(description = "选项H")
    private String optionH;

    @ExcelProperty(value = "选项I", index = 18)
    @Schema(description = "选项I")
    private String optionI;

    @ExcelProperty(value = "选项J", index = 19)
    @Schema(description = "选项J")
    private String optionJ;
}
