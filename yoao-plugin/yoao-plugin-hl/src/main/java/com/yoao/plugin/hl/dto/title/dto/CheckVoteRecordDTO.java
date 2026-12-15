package com.yoao.plugin.hl.dto.title.dto;

 
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-05-15 14:51
 **/
@Schema(description = "提交投票结果返回参数")
@Data
public class CheckVoteRecordDTO implements Serializable {
    private static final long serialVersionUID = -348547782037527534L;
    @Schema(description = "问卷编码")
    private String voteCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "版本号")
    private String voteVersionsCode;

    @Schema(description = "最新版本号")
    private String newVoteVersionsCode;

    @Schema(description = "是否支持重新投票")
    private String isAgainVote;

    @Schema(description = "投票结果 父：117103125558098888734717")
    private String voteResult;

    @Schema(description = "题目显示（分不分页）")
    private String titleShow;

    @Schema(description = "开始时间")
    private LocalDateTime startingTime;

    @Schema(description = "截止时间")
    @DateTimeFormat
    private LocalDateTime deadline;

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题目版本编码")
    private String titleVersionsCode;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "可选数量")
    private Integer voteOptionNum;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "分享人编码")
    private String shareCustomerCode;

    @Schema(description = "分享人id")
    private Long shareCustomerUserId;

    @Schema(description = "海报配图")
    private String posterUrl;

    @Schema(description = "是否跳转")
    private String isSkip;
}
