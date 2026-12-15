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
 * @create: 2024-01-03 11:04
 **/
@Schema(description = "答题解析返回参数")
@Data
public class AnswerPaperTitleAnalysisResp implements Serializable {
    private static final long serialVersionUID = -6714437804437245614L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "试卷版本编码--最新的（重新答题使用）")
    private String paperVersionsCode;
    @Schema(description = "当前试卷版本")
    private String currentPaperVersionsCode;
    @Schema(description = "得分")
    private Integer customerScore;
    @Schema(description = "总分")
    private Integer score;
    @Schema(description = "用时")
    private Long useTime;
    @Schema(description = "题目数量")
    private Integer titleNum;
    @Schema(description = "正确率")
    private Integer accuracy;
    @Schema(description = "试卷状态")
    private String status;
    @Schema(description = "是否显示答题成绩")
    private String isAnswerShowScore;
    @Schema(description = "是否支持重新答题")
    private String isAgainAnswer;
    @Schema(description = "我的作答")
    private List<MyAnswerCardResp> myAnswerCardRespList;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "最高等级身份名称")
    private String businessIdentityName;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "客户头像")
    private String headImg;
    @Schema(description = "是否本人")
    private String isOneself;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "点评人编码")
    private String commentCustomerCode;
    @Schema(description = "点评人名称")
    private String commentCustomerName;
    @Schema(description = "推荐学习主图")
    private List<String> recommendStudyImgMainList;
    @Schema(description = "是否有推荐学习")
    private String isHaveRecommendStudy;
    @Schema(description = "点评人员班长团最高身份")
    private String monitorGroupHighestIdentity;
    @Schema(description = "点评人员班长团最高身份名称")
    private String monitorGroupHighestIdentityName;
    @Schema(description = "关联推荐学习")
    private String relevanceRecommendStudyType;
    @Schema(description = "题目模版")
    private String titleTemplateUrl;
    @Schema(description = "题目模版名称")
    private String titleTemplateName;
    @Schema(description = "是否优秀")
    private String isExcellent;
    @Schema(description = "客户excel答案链接")
    private String excelUrl;
    @Schema(description = "是否支持重新答题(最新版本)")
    private String newIsAgainAnswer;
}
