package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 11:20
 **/
@Schema(description = "添加问卷")
@Data
public class AddVoteReq extends BaseRequest {
    private static final long serialVersionUID = -3245670003188107875L;
    @Schema(description = "问卷名称")
    private String voteName;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "是否支持重新投票")
    private String isAgainVote;
    @Schema(description = "题目显示（分不分页）")
    private String titleShow;
    @Schema(description = "投票结果")
    private String voteResult;
    @Schema(description = "是否配置答题起止时间")
    private String isConfigurationTime;
    @Schema(description = "起始时间")
    private Long startingTime;
    @Schema(description = "截止时间")
    private Long deadline;
    @Schema(description = "是否配置用户身份")
    private String isConfigurationUserIdentity;
    @Schema(description = "指定用户身份")
    private List<String> voteIdentityCodes;
    @Schema(description = "题目设置")
    private List<VoteScoreInfo> voteScoreInfos;
    @Schema(description = "海报配图", requiredMode = Schema.RequiredMode.REQUIRED)
    private String posterUrl;
    @Schema(description = "是否跳转")
    private String isSkip;

}
