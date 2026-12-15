package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/11/6 17:18
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-11-06 17:18
 **/
@Schema(description = "保存客户答案请求参数")
@Data
public class SaveCustomerOptionsInfo {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "客户选项")
    private List<String> customerOptions;
    @Schema(description = "客户答案 仅限'问题'类型传")
    private String customerAnswer;
}
