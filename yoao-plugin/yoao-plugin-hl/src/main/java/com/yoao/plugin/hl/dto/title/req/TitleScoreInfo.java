package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-12 15:23
 **/
@Schema(description = "设置试卷请求参数")
@Data
public class TitleScoreInfo {
    @Schema(description = "题目编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleCode;
    @Schema(description = "版本号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleVersionsCode;
    @Schema(description = "分值", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer score;
    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sort;
    @Schema(description = "交换体编码")
    private String exchangeCode;
}
