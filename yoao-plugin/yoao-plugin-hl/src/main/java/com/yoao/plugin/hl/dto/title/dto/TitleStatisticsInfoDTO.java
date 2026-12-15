package com.yoao.plugin.hl.dto.title.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-25 09:52
 **/
@Schema(description = "题目信息统计返回参数")
@Data
public class TitleStatisticsInfoDTO extends BaseRequest {
    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "题目版本")
    private String titleVersionsCode;

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "核心关键词")
    private String kernelKeyword;

    @Schema(description = "试卷版本")
    private String paperVersionsCode;

    @Schema(description = "交换体编码")
    private String exchangeCode;
}
