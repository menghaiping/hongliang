package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-05-09 08:43
 **/
@Schema(description = "提交客户试卷请求参数")
@Data
public class SubmitCustomerTitleInfo {
    @Schema(description = "题目code")
    private String titleCode;
    @Schema(description = "客户答案")
    private List<SubmitCustomerInfo> submitCustomerInfos;
}
