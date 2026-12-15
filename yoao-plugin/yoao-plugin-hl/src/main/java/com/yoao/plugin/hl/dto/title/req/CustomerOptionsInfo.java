package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-13 16:35
 **/
@Schema(description = "提交客户问卷请求参数")
@Data
public class CustomerOptionsInfo {
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "客户选项")
    private List<String> customerOptions;
    @Schema(description = "客户答案 仅限'问题'类型传")
    private String customerAnswer;
}
