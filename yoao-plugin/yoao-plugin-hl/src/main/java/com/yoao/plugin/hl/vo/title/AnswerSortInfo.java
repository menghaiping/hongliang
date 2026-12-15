package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-10 13:17
 **/
@Schema(description = "题目统计返回参数")
@Data
public class AnswerSortInfo {
    @Schema(description = "答案")
    private String answer;
    @Schema(description = "答案排序")
    private Integer answerSort;
    @Schema(description = "正确率")
    private Integer accuracy;

}
