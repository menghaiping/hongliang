package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/14 17:24
 */
@Schema(description = "修改调研问卷请求参数")
@Data
public class UpdateSurveyVoteReq extends BaseRequest {
    private static final long serialVersionUID = 1317107196678338846L;

    @Schema(description = "调研问卷编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String surveyVoteCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "是否跳转")
    private String isSkip;

    @Schema(description = "题目显示")
    private String titleShow;

    @Schema(description = "投票结果")
    private String voteResult;

    @Schema(description = "结果显示内容")
    private String voteResultShow;

    @Schema(description = "是否生成报告")
    private String isGeneralReport;

    @Schema(description = "分析维度/标准")
    private String reportAnalyse;

    @Schema(description = "附件链接")
    private String fileUrl;

    @Schema(description = "附件名称")
    private String fileName;

    @Schema(description = "推送报告")
    private String reportPush;

    @Schema(description = "是否支持重新投票")
    private String isAgainVote;

    @Schema(description = "是否配置用户身份")
    private String isConfigurationUserIdentity;

    @Schema(description = "指定用户身份")
    private List<String> voteIdentityCodes;

    @Schema(description = "海报配图")
    private String posterUrl;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "页码信息")
    private List<SurveyVotePageInfoReq> surveyVotePageReqs;

    @Schema(description = "小程序类目 父：17915474775940001857890")
    private String miniCategory;
}
