package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-03 11:05
 **/
@Schema(description = "答题解析请求参数")
@Data
public class AnswerPaperTitleAnalysisReq extends BaseRequest {
    private static final long serialVersionUID = -7432970827253013749L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
}
