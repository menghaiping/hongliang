package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-25 13:46
 **/
@Schema(description = "投票记录返回参数")
@Data
public class VoteRecordDTO implements Serializable {
    private static final long serialVersionUID = 1552764181599928572L;
    @Schema(description = "投票编码")
    private String paperCustomerCode;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷版本")
    private String voteVersionsCode;
    @Schema(description = "问卷名称")
    private String voteName;
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "关联入口")
    private String entranceSource;
    @Schema(description = "问卷类型  1问卷 2调研问卷")
    private String voteType;
}
