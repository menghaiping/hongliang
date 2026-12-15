package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-27 18:33
 **/
@Schema(description = "答案，(仅仅用于填空，问答)")
@Data
public class AnswerInfo {
    @Schema(description = "名称")
    private String name;

    @Schema(description = "排序")
    private Integer answerSort;
}
