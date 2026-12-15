package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/7/3 12:30
 */
@Data
@Schema(description = "分组排行榜列表返回参数")
public class GroupRankingListDTO implements Serializable {
    private static final long serialVersionUID = -5718431432158928136L;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
    @Schema(description = "试卷或投票编码")
    private String paperOrVoteCode;
    @Schema(description = "版本编码")
    private String versionsCode;
}
