package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/15 16:07
 */
@Schema(description = "选项信息")
@Data
public class TitleOptionInfo {
    @Schema(description = "选项编码")
    private String optionCode;
    @Schema(description = "选项名称")
    private String optionName;
    @Schema(description = "选项排序")
    private Integer sort;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "是否是答案")
    private String isAnswer;
}
