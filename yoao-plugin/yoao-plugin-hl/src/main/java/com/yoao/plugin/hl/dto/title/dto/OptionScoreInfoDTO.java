package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 11:22
 */
@Schema(description = "调研问卷选项分值信息返回参数")
@Data
public class OptionScoreInfoDTO {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "题目选项编码")
    private String titleOptionCode;
    @Schema(description = "选项分值")
    private Integer optionScore;
    @Schema(description = "核算类型")
    private String calculateType;
    @Schema(description = "题目满分")
    private Long titleFullMark;
    @Schema(description = "所有负计分总值")
    private Integer allLoseScore;

}
