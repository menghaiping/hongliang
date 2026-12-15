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
 * @create: 2024-03-22 17:35
 **/
@Schema(description = "查看问卷答卷数据返回参数")
@Data
public class CheckVoteAnswerDataResp implements Serializable {
    private static final long serialVersionUID = 5400325501561534512L;
    @Schema(description = "用户id")
    private Long customerUserId;
    @Schema(description = "姓名")
    private String customerName;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "提交答卷时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "所用时间")
    private String useTime;
    @Schema(description = "来源")
    private String sourceName;
    @Schema(description = "题干名称")
    private List<VoteCustomerInfo> voteCustomerInfoList;
    @Schema(description = "客户作答code")
    private String paperCustomerCode;
    @Schema(description = "答题入口来源 字典值")
    private String entranceSource;
    @Schema(description = "答题入口来源")
    private String entranceSourceName;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "分享人,分享人姓名+客户ID")
    private String shareCustomer;
    @Schema(description = "组号(桌号)")
    private String groupNo;
}
