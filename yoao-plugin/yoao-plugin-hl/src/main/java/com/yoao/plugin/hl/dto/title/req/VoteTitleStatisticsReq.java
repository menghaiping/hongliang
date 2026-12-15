package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-01 09:17
 **/
@Schema(description = "问卷题目统计请求参数")
@Data
public class VoteTitleStatisticsReq extends BaseRequest {
    private static final long serialVersionUID = -8951162799705736110L;
    @Schema(description = "问卷编码")
    private String voteCode;

    @Schema(description = "客户code")
    private String customerCode;

    @Schema(description = "提交答卷开始时间")
    private Long submitTimeStartStamp;
    @Schema(description = "提交答卷结束时间")
    private Long submitTimeEndStamp;
    @Schema(description = "提交答卷开始时间", hidden = true)
    private LocalDateTime submitTimeStart;
    @Schema(description = "提交答卷结束时间", hidden = true)
    private LocalDateTime submitTimeEnd;

    @Schema(description = "关联入口code（课期code）")
    private String entranceCode;
}
