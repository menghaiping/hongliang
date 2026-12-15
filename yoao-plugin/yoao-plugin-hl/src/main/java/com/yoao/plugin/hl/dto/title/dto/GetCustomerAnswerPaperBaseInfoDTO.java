package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/25 17:43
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
 * @create: 2025-04-25 17:43
 **/
@Schema(description = "获取客户答案数据返回参数")
@Data
public class GetCustomerAnswerPaperBaseInfoDTO {
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "题目模版")
    private String titleTemplateUrl;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "答题入口编码")
    private String entranceCode;

}
