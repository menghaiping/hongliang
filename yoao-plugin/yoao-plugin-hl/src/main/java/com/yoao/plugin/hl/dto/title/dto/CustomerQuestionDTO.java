package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/11/10 20:01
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
 * @create: 2025-11-10 20:01
 **/
@Data
public class CustomerQuestionDTO {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "题目问题")
    private String titleName;
    @Schema(description = "客户答案")
    private String customerAnswer;
    @Schema(description = "排序")
    private Integer sort;
}
