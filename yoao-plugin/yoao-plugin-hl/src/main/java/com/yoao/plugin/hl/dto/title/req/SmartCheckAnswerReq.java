package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/8/11 16:02
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-08-11 16:02
 **/
@Schema(description = "智能校验答案")
@Data
public class SmartCheckAnswerReq {
    @Schema(description = "排序")
    private Integer answerSort;
    @Schema(description = "答案")
    private String answer;
    @Schema(description = "客户答案")
    private String customerAnswer;
    @Schema(description = "版本编码")
    private String titleVersionsCode;
}
