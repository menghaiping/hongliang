package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-05-15 14:43
 **/
@Schema(description = "提交投票结果返回参数")
@Data
public class CheckVoteRecordResp implements Serializable {
    private static final long serialVersionUID = -25735898121750450L;
    @Schema(description = "问卷编码")
    private String voteCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "版本号")
    private String voteVersionsCode;

    @Schema(description = "是否支持重新投票")
    private String isAgainVote;

    @Schema(description = "投票结果 父：117103125558098888734717")
    private String voteResult;

    @Schema(description = "题目显示（分不分页）")
    private String titleShow;

    @Schema(description = "开始时间")
    private LocalDateTime startingTime;

    @Schema(description = "截止时间")
    private LocalDateTime deadline;

    @Schema(description = "题目信息")
    private List<TitleInfo> titleInfos;

    @Schema(description = "是否收集中")
    private String isCollecting;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "最高等级身份名称")
    private String businessIdentityName;

    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;

    @Schema(description = "客户头像")
    private String headImg;

    @Schema(description = "分享人编码")
    private String shareCustomerCode;

    @Schema(description = "分享人id")
    private Long shareCustomerUserId;

    @Schema(description = "海报配图")
    private String posterUrl;

    @Schema(description = "是否跳转")
    private String isSkip;

    @Schema(description = "是否本人")
    private String isOneself;
}
