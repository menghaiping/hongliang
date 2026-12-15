package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.yoao.plugin.hl.dto.title.req.IdentityInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 14:57
 */
@Schema(description = "客户调研问卷返回参数")
@Data
public class CustomerSurveyVoteDtlResp implements Serializable {
    private static final long serialVersionUID = 7582549217869860219L;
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
    @Schema(description = "身份信息")
    private List<IdentityInfo> voteIdentityInfos;
    @Schema(description = "海报配图")
    private String posterUrl;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "是否有身份")
    private String isHaveIdentity;
    @Schema(description = "附件链接")
    private String fileUrl;
    @Schema(description = "附件名称")
    private String fileName;
    @Schema(description = "页码信息")
    private List<SurveyVotePageInfoResp> surveyVotePageInfoRespList;
    @Schema(description = "客户调研问卷编码")
    private String surveyVoteCustomerCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户ID")
    private Long customerUserId;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "客户分值")
    private Integer customerScore;
    @Schema(description = "字典客户课程等级")
    private String customerCourseLevel;
    @Schema(description = "客户课程等级")
    private String customerCourseLevelName;

}
