package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-25 10:48
 **/
@Schema(description = "查看问卷答卷数据返回参数")
@Data
public class VoteCustomerInfoDTO {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "排序")
    private Long sort;
    @Schema(description = "题干名称")
    private String titleStemName;
    @Schema(description = "题型")
    private String titleType;

}
