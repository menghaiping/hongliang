package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/20 17:51
 */
@Schema(description = "开始问卷请求参数")
@Data
public class BeginSurveyVoteReq extends BaseRequest {
    private static final long serialVersionUID = -1106999335086158025L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "调研问卷版本编码")
    private String surveyVoteVersionCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;
    @Schema(description = "分享人id")
    private Long shareCustomerUserId;
    @Schema(description = "系统终端编码")
    private String terminalCode;
    @Schema(description = "是否重新回答")
    private String isReAnswer;
}
