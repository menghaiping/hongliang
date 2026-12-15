package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/1/26 11:18
 */
@Schema(description = "智能校验客户答案明细")
@Data
public class SmartCheckAnswerDtl {
    @Schema(description = "是否正确")
    private Integer isTrue;
    @Schema(description = "排序")
    private Integer sort;
}
