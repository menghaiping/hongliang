package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-22 10:24
 **/
@Schema(description = "查看答题成绩返回参数")
@Data
public class CheckAnswerGradeResp extends BaseRequest {
    private static final long serialVersionUID = -4504509207519946666L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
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
    @Schema(description = "来源,父：115992064299818888380241")
    private String source;
    @Schema(description = "来源")
    private String sourceName;
    @Schema(description = "分数")
    private Integer score;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "试卷版本")
    private String paperVersionsCode;
    @Schema(description = "关联名称")
    private String relevanceName;
    @Schema(description = "题目模版")
    private String titleTemplateUrl;
    @Schema(description = "题目模版名称")
    private String titleTemplateName;
    @Schema(description = "组号(桌号)")
    private String groupNo;
    @Schema(description = "题目数量")
    private Integer titleCount;
    @Schema(description = "总分值")
    private Integer totalScore;
    @Schema(description = "分享人编码")
    private String shareCustomerCode;
    @Schema(description = "分享人id")
    private Long shareCustomerUserId;
    @Schema(description = "分享人名称")
    private String shareCustomerName;
}
