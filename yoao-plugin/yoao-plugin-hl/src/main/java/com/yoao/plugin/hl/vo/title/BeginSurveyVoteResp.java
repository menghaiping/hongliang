package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/20 17:49
 */
@Schema(description = "开始答卷返回参数")
@Data
public class BeginSurveyVoteResp implements Serializable {
    private static final long serialVersionUID = -5627654778855138483L;
    @Schema(description = "问卷编码")
    private String surveyVoteCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "问卷版本编码")
    private String surveyVoteVersionsCode;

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

    @Schema(description = "页码信息")
    private List<SurveyVotePageInfoResp> surveyVotePageInfoRespList;

    @Schema(description = "客户调研问卷编码")
    private String surveyVoteCustomerCode;

    @Schema(description = "是否已答")
    private String isAnswered;

    @Schema(description = "是否有遗留未答")
    private String isHaveUnAnswered;

}
