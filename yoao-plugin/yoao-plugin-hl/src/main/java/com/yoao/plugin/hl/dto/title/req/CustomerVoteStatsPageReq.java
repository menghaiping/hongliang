package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 17:24
 */
@Schema(description = "客户调研问卷统计列表请求参数")
@Data
public class CustomerVoteStatsPageReq extends PageRequest {
    private static final long serialVersionUID = -4720504947331491479L;
    @Schema(description = "调研问卷编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String surveyVoteCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "共创客服经理编码")
    private String customerManagerManCode;
    @Schema(description = "分享人编码")
    private String shareCustomerCode;
    @Schema(description = "提交时间")
    private String submitTime;
    @Schema(description = "提交时间--起始", hidden = true)
    private LocalDateTime submitTimeBegin;
    @Schema(description = "提交时间--起始")
    private Long submitTimeBeginLong;
    @Schema(description = "提交时间--结束", hidden = true)
    private LocalDateTime submitTimeEnd;
    @Schema(description = "提交时间--结束")
    private Long submitTimeEndLong;
    @Schema(description = "答题入口编码")
    private String entranceCode;

}
