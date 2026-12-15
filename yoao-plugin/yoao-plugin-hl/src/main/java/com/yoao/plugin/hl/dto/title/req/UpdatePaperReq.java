package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-16 17:51
 **/
@Schema(description = "修改试卷请求参数")
@Data
public class UpdatePaperReq extends BaseRequest {
    private static final long serialVersionUID = -2221095150409585604L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "试卷标签")
    private List<String> tags;
    @Schema(description = "答题说明")
    private String explain;
    @Schema(description = "答题时间")
    private Long answerTime;
    @Schema(description = "题目显示")
    private String titleShow;
    @Schema(description = "是否跳过答题")
    private String isJump;
    @Schema(description = "是否支持重新答题")
    private String isAgainAnswer;
    @Schema(description = "是否立即显示成绩")
    private String isAnswerShowScore;
    @Schema(description = "其他配置")
    private String otherConfiguration;
    @Schema(description = "是否配置答题说明")
    private String isConfigurationExplain;
    @Schema(description = "是否配置答题时间")
    private String isConfigurationTime;
    @Schema(description = "题目分值")
    private List<TitleScoreInfo> titleScoreInfos;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "关联推荐学习")
    private String relevanceRecommendStudyType;
    @Schema(description = "推荐学习-手动")
    private List<RecommendStudyReq> recommendStudyReqs;
    @Schema(description = "推荐学习-智能")
    private List<RecommendStudyReq> smartRecommendStudyReqs;
    @Schema(description = "智能推荐学习数量")
    private Integer smartRecommendStudyNum;
    @Schema(description = "题目模版")
    private String titleTemplateUrl;
    @Schema(description = "题目模版名称")
    private String titleTemplateName;
    @Schema(description = "是否配置用户身份")
    private String isConfigurationUserIdentity;
    @Schema(description = "指定用户身份")
    private List<String> identityCodes;
    @Schema(description = "归属分组")
    private String belongGroup;
    @Schema(description = "考试类型 父：117811526947318888575619")
    private String testType;
    @Schema(description = "选题方式 父：117811528032908888024119")
    private String chooseTitleType;
    @Schema(description = "选题数量")
    private Integer chooseTitleNum;
    @Schema(description = "小程序类目 父：17915474775940001857890")
    private String miniCategory;
    @Schema(description = "海报配图")
    private String posterUrl;
}
