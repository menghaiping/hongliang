package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/15 10:43
 */
@Schema(description = "修改调研问卷状态请求参数")
@Data
public class UpdateSurveyVoteStatusReq extends BaseRequest {
    private static final long serialVersionUID = -6683599875953075851L;
    @Schema(description = "调研问卷编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String surveyVoteCode;
    @Schema(description = "状态，父：117605199235618888763996", requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;
}
