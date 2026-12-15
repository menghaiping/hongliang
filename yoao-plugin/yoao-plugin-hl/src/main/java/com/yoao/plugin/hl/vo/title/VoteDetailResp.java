package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.yoao.plugin.hl.dto.title.req.IdentityInfo;
import com.yoao.plugin.hl.dto.title.req.VoteScoreInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 17:03
 **/
@Schema(description = "查看问卷返回参数")
@Data
public class VoteDetailResp implements Serializable {
    private static final long serialVersionUID = 6985831392304325324L;
    @Schema(description = "问卷编码")
    private String voteCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "版本号")
    private String voteVersionsCode;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态")
    private String statusName;

    @Schema(description = "创建时间")
    @DateTimeFormat
    private LocalDateTime gmtCreate;

    @Schema(description = "修改时间")
    @DateTimeFormat
    private LocalDateTime gmtModified;

    @Schema(description = "题目显示（分不分页）")
    private String titleShow;

    @Schema(description = "投票结果")
    private String voteResult;

    @Schema(description = "是否支持重新投票")
    private String isAgainVote;

    @Schema(description = "起始时间")
    @DateTimeFormat
    private LocalDateTime startingTime;

    @Schema(description = "截止时间")
    @DateTimeFormat
    private LocalDateTime deadline;

    @Schema(description = "是否配置答题起止时间")
    private String isConfigurationTime;

    @Schema(description = "是否配置用户身份")
    private String isConfigurationUserIdentity;

    @Schema(description = "投票信息")
    private List<VoteScoreInfo> voteInfos;

    @Schema(description = "身份信息")
    private List<IdentityInfo> voteIdentityInfos;

    @Schema(description = "海报配图")
    private String posterUrl;

    @Schema(description = "是否跳转")
    private String isSkip;

}
