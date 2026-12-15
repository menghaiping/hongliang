package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-09 14:29
 **/
@Schema(description = "填空题作答信息")
@Data
public class FillAnswerInfo {
    @Schema(description = "得分")
    private Integer score;
    @Schema(description = "是否正确")
    private String isTrue;
    @Schema(description = "答案排序")
    private Integer answerSort;
}
