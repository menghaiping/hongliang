package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 11:11
 **/
@Schema(description = "选择题目---批量添加 请求参数")
@Data
public class BatchChoiceTitle {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "分值，试卷的时候传")
    private Integer score;
    @Schema(description = "可选数量,问卷的时候传")
    private Integer voteOptionNum;
}
