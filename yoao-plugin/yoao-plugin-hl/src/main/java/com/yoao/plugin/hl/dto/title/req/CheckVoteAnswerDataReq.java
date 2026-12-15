package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-22 17:34
 **/
@Schema(description = "问卷答卷数据")
@Data
public class CheckVoteAnswerDataReq extends PageRequest {
    private static final long serialVersionUID = 6901396652839676078L;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷版本编码")
    private String voteVersionsCode;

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
