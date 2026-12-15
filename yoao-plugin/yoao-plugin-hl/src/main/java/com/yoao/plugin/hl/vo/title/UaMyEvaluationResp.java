package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 移动端-我的测评列表响应参数
 */
@Schema(description = "移动端-我的测评列表响应参数")
@Data
public class UaMyEvaluationResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "类型 1-试卷 2-调研问卷")
    private String type;

    @Schema(description = "客户答题记录编码")
    private String paperCustomerCode;

    @Schema(description = "试卷/调研问卷编码")
    private String paperOrVoteCode;

    @Schema(description = "版本编码")
    private String versionsCode;

    @Schema(description = "试卷/调研问卷名称")
    private String name;

    @Schema(description = "满分分值（调研问卷无）")
    private Integer fullScore;

    @Schema(description = "题目数量")
    private Integer titleNum;

    @Schema(description = "答题时长")
    private Long useTime;

    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @Schema(description = "得分（调研问卷无）")
    private String score;

    @Schema(description = "归属分组（学科）")
    private String belongGroup;

    @Schema(description = "归属分组（学科）")
    private String belongGroupName;
}
