package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/23 10:54
 */
@Schema(description = "获取海报配图请求参数")
@Data
public class GetSurveyVotePosterUrlReq extends BaseRequest {
    private static final long serialVersionUID = 6170240084502017099L;
    @Schema(description = "调研问卷版本编码")
    private String surveyVoteVersionsCode;
}
