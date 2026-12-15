package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 移动端-我的测评列表请求参数
 */
@Schema(description = "移动端-我的测评列表请求参数")
@Data
public class UaMyEvaluationReq extends PageRequest {
    private static final long serialVersionUID = 1L;

    @Schema(description = "客户编码（从token获取）", hidden = true)
    private String customerCode;

    @Schema(description = "归属分组（学科）")
    private String belongGroup;

    @Schema(description = "试卷、调研问卷名称")
    private String paperOrSurveyVoteName;
}
