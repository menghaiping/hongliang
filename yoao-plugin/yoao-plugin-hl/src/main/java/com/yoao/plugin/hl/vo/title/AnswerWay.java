package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/15 13:34
 */
@Schema(description = "答题方式返回参数")
@Data
public class AnswerWay {
    @Schema(description = "答题方式编码")
    private String code;
    @Schema(description = "答题方式名称")
    private String name;
}
