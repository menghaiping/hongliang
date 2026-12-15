package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-26 17:12
 **/
@Schema(description = "获取试卷设置信息返回参数")
@Data
public class GetPaperSetInfoResp implements Serializable {
    private static final long serialVersionUID = 8377520826050002590L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "题目数量")
    private Integer titleNum;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "是否展示答题说明")
    private String explain;
    @Schema(description = "题目显示（分不分页）")
    private String titleShow;
    @Schema(description = "答题时间")
    private Long answerTime;
    @Schema(description = "是否立即显示答题成绩")
    private String isAnswerShowScore;
    @Schema(description = "是否跳过答题")
    private String isJump;
    @Schema(description = "是否支持重新答题")
    private String isAgainAnswer;
    @Schema(description = "分值")
    private Integer score;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "其他配置")
    private String otherConfiguration;
    @Schema(description = "是否配置答题说明")
    private String isConfigurationExplain;
    @Schema(description = "是否配置答题时间")
    private String isConfigurationTime;
    @Schema(description = "试卷版本号")
    private String paperVersionsCode;
    @Schema(description = "题目详情")
    private List<GetPaperTitlePageResp> getPaperTitlePageRespList;
    @Schema(description = "是否已答")
    private String isAnswered;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "是否收集中")
    private String isCollecting;
    @Schema(description = "关联推荐学习")
    private String relevanceRecommendStudyType;
    @Schema(description = "是否有身份")
    private String isHaveIdentity;
    @Schema(description = "考试类型 父：117811526947318888575619")
    private String testType;
    @Schema(description = "选题方式 父：117811528032908888024119")
    private String chooseTitleType;

}
