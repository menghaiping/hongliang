package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-25 13:26
 **/
@Schema(description = "添加问卷请求参数")
@Data
public class OptionRelevance {
    @Schema(description = "选项code")
    private String optionCode;
    @Schema(description = "关联sort")
    private Integer relevanceSort;
    @Schema(description = "是否直接结束")
    private String isEnd;
}
