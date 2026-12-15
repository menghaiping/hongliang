package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/22 17:08
 */
@Schema(description = "客户调研问卷统计列表返回参数")
@Data
public class CustomerVoteStatsResp implements Serializable {
    private static final long serialVersionUID = 4778357147310964414L;
    @Schema(description = "调研问卷编码")
    private String surveyVoteCode;
    @Schema(description = "调研问卷版本编码")
    private String surveyVoteVersionsCode;
    @Schema(description = "客户调研问卷编码")
    private String surveyVoteCustomerCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "用户ID")
    private Long customerUserId;
    @Schema(description = "客户姓名")
    private String customerName;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "答题数量")
    private Integer answerNum;
    @Schema(description = "答题时长")
    private String userTime;
    @Schema(description = "总计分")
    private Integer totalScore;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "组号(桌号)")
    private String groupNo;
    @Schema(description = "系统终端编码")
    private String terminalCode;
    @Schema(description = "系统终端名称")
    private String terminalName;
    @Schema(description = "共创客服经理工号")
    private String customerManagerManCode;
    @Schema(description = "共创客服经理名称")
    private String customerManagerManName;
    @Schema(description = "分享人编码")
    private String shareCustomerCode;
    @Schema(description = "分享人id")
    private Long shareCustomerUserId;
    @Schema(description = "分享人名称")
    private String shareCustomerName;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private String submitTime;
    @Schema(description = "提交时间")
    private String submitTimeString;
}
