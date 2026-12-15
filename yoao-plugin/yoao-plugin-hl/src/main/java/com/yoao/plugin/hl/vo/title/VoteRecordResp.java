package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-25 13:32
 **/
@Schema(description = "投票记录返回参数")
@Data
public class VoteRecordResp implements Serializable {
    private static final long serialVersionUID = 7378296754784211684L;
    @Schema(description = "投票编码")
    private String paperCustomerCode;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷版本")
    private String voteVersionsCode;
    @Schema(description = "问卷名称")
    private String voteName;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "关联类型")
    private String relevanceType;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 字典值")
    private String entranceSource;
    @Schema(description = "答题入口来源")
    private String entranceSourceName;
    @Schema(description = "问卷类型  1问卷 2调研问卷")
    private String voteType;
}
