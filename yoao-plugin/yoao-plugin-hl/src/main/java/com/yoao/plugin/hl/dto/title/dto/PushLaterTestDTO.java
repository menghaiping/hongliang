package com.yoao.plugin.hl.dto.title.dto;

 
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/26 17:11
 */
@Schema(description = "推送后的课中作业 返回参数")
@Data
public class PushLaterTestDTO implements Serializable {
    private static final long serialVersionUID = 5772769476550814356L;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "分值")
    private Integer score;
    @Schema(description = "进度")
    private String schedule;
    @Schema(description = "题目总数")
    private Integer titleNum;
    @Schema(description = "版本编码")
    private String versionsCode;
    @Schema(description = "1试卷、2问卷")
    private String paperOrVoteType;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "是否立即显示答题成绩")
    private String isAnswerShowScore;
}
