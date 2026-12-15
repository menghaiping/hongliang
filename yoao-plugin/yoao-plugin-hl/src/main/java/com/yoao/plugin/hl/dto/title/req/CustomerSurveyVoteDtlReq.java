package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 14:55
 */
@Schema(description = "客户答卷详情请求参数")
@Data
public class CustomerSurveyVoteDtlReq extends BaseRequest {
    private static final long serialVersionUID = -1588791491514852009L;
    @Schema(description = "客户调研问卷编码")
    private String surveyVoteCustomerCode;
}
