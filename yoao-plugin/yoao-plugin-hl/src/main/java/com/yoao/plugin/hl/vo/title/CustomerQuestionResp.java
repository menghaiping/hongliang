package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/11/10 19:44
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-11-10 19:44
 **/
@Schema(description = "客户问题")
@Data
public class CustomerQuestionResp {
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
