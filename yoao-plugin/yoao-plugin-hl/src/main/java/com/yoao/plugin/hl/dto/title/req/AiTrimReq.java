package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/17 11:01
 */
@Data
@Schema(description = "AI整理请求参数")
public class AiTrimReq extends BaseRequest {
    private static final long serialVersionUID = 7084673901382209489L;
    @Schema(description = "调研问卷版本编码")
    private String surveyVoteVersionsCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "内容")
    private String content;

}
