package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-22 10:23
 **/
@Schema(description = "查看答题成绩请求参数")
@Data
public class CheckAnswerGradeReq extends PageRequest {
    private static final long serialVersionUID = 2659109332683101491L;
    @Schema(description = "试卷编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paperCode;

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
