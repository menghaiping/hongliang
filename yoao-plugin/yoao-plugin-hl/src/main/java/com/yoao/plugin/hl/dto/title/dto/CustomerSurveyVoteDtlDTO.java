package com.yoao.plugin.hl.dto.title.dto;

 
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 15:03
 */
@Schema(description = "客户调研问卷返回参数")
@Data
public class CustomerSurveyVoteDtlDTO implements Serializable {
    private static final long serialVersionUID = -3100241554811571272L;
    @Schema(description = "问卷编码")
    private String surveyVoteCode;
    @Schema(description = "问卷版本编码")
    private String surveyVoteVersionsCode;
    @Schema(description = "问卷名称")
    private String surveyVoteName;
    @Schema(description = "是否跳转")
    private String isSkip;
    @Schema(description = "题目显示，父：117787441574758888746972")
    private String titleShow;
    @Schema(description = "投票结果")
    private String voteResult;
    @Schema(description = "结果显示内容，父：117787444573948888774489")
    private String voteResultShow;
    @Schema(description = "是否支持重新投票")
    private String isAgainVote;
    @Schema(description = "是否配置用户身份")
    private String isConfigurationUserIdentity;
    @Schema(description = "海报配图")
    private String posterUrl;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "是否有身份")
    private String isHaveIdentity;
    @Schema(description = "客户调研问卷编码")
    private String surveyVoteCustomerCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户ID")
    private Long customerUserId;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "客户分值")
    private Integer customerScore;
    @Schema(description = "附件链接")
    private String fileUrl;
    @Schema(description = "附件名称")
    private String fileName;
}
