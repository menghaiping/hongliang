package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/14 17:59
 */
@Schema(description = "调研问卷列表返回参数")
@Data
public class SurveyVotePageDTO implements Serializable {
    private static final long serialVersionUID = 3349914418987491220L;
    @Schema(description = "问卷编码")
    private String surveyVoteCode;

    @Schema(description = "问卷版本编码")
    private String surveyVoteVersionsCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "题目数量")
    private Integer titleNum;

    @Schema(description = "跳题逻辑")
    private String isSkip;

    @Schema(description = "题目显示")
    private String titleShow;

    @Schema(description = "投票结果")
    private String voteResult;

    @Schema(description = "分析报告")
    private String isGeneralReport;

    @Schema(description = "重新答题")
    private String isAgainVote;

    @Schema(description = "是否配置用户身份")
    private String isConfigurationUserIdentity;

    @Schema(description = "参与人数")
    private Integer participantNum;

    @Schema(description = "参与人次")
    private Integer participationCount;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "创建时间")
    private String gmtCreate;

    @Schema(description = "最近修改时间")
    private String gmtModified;

    @Schema(description = "状态")
    private String status;
}
