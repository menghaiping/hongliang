package com.yoao.plugin.hl.dto.title.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-05-15 09:59
 **/
@Schema(description = "查看客户作答试卷信息")
@Data
public class CheckPaperCustomerInfoDTO implements Serializable {
    private static final long serialVersionUID = -6113099006138492096L;
    @Schema(description = "id")
    private Long id;
    @Schema(description = "试卷名称")
    private String paperName;
    //@Schema(description = "总分")
    //private Integer score;
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
    @Schema(description = "正确率")
    private Double accuracy;
    @Schema(description = "试卷状态")
    private String status;
    @Schema(description = "是否显示答题成绩")
    private String isAnswerShowScore;
    @Schema(description = "是否支持重新答题")
    private String isAgainAnswer;
    @Schema(description = "客户开始作答时间")
    private LocalDateTime gmtCreate;
    @Schema(description = "试卷版本")
    private String paperVersionsCode;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "题目分值")
    private Integer titleScore;
    @Schema(description = "答题用时")
    private Long useTime;
    @Schema(description = "最新试卷版本")
    private String newPaperVersionsCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "点评")
    private String comment;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "点评人编码")
    private String commentCustomerCode;
    @Schema(description = "关联推荐学习")
    private String relevanceRecommendStudyType;
    @Schema(description = "当前试卷版本")
    private String currentPaperVersionsCode;
    @Schema(description = "题目模版")
    private String titleTemplateUrl;
    @Schema(description = "题目模版名称")
    private String titleTemplateName;
    @Schema(description = "是否优秀")
    private String isExcellent;
    @Schema(description = "评论人身份名称")
    private String commentIdentityName;
    @Schema(description = "是否支持重新答题(最新版本)")
    private String newIsAgainAnswer;
    @Schema(description = "交换编码")
    private String exchangeCode;
    @Schema(description = "选题方式")
    private String chooseTitleType;
}
