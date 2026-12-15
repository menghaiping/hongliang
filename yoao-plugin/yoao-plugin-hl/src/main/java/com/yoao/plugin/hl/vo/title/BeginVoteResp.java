package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-25 11:13
 **/
@Schema(description = "开始投票")
@Data
public class BeginVoteResp implements Serializable {
    private static final long serialVersionUID = -7745672100635162298L;

    @Schema(description = "问卷编码")
    private String voteCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "版本号")
    private String voteVersionsCode;

    @Schema(description = "是否支持重新投票")
    private String isAgainVote;

    @Schema(description = "题目显示（分不分页）")
    private String titleShow;

    @Schema(description = "投票结果")
    private String voteResult;

    @Schema(description = "是否配置答题起止时间")
    private String isConfigurationTime;

    @Schema(description = "是否配置用户身份")
    private String isConfigurationUserIdentity;

    @Schema(description = "起始时间")
    private LocalDateTime startingTime;

    @Schema(description = "截止时间")
    private LocalDateTime deadline;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "投票题目信息")
    private List<VoteInfo> voteInfos;

    @Schema(description = "是否已答")
    private String isAnswered;

    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;

    @Schema(description = "是否收集中")
    private String isCollecting;

    @Schema(description = "是否有身份")
    private String isHaveIdentity;

    @Schema(description = "分享人编码")
    private String shareCustomerCode;

    @Schema(description = "分享人id")
    private Long shareCustomerUserId;

    @Schema(description = "海报配图")
    private String posterUrl;

    @Schema(description = "是否跳转")
    private String isSkip;
}
