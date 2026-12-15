package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.yoao.plugin.hl.dto.title.req.IdentityInfo;
import com.yoao.plugin.hl.dto.title.req.RecommendStudyReq;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 09:16
 **/
@Schema(description = "试卷详情返回参数")
@Data
public class GetPaperDetailResp implements Serializable {
    private static final long serialVersionUID = -6286358733233056636L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "创建时间")
    @DateTimeFormat
    private LocalDateTime gmtCreate;
    @Schema(description = "修改时间")
    @DateTimeFormat
    private LocalDateTime gmtModified;
    @Schema(description = "标签名称")
    private List<String> tagNames;
    @Schema(description = "标签code")
    private List<String> tagCodes;
    @Schema(description = "题目显示")
    private String titleShow;
    @Schema(description = "答题时间")
    private Long answerTime;
    @Schema(description = "是否支持重新答题")
    private String isAgainAnswer;
    @Schema(description = "答题说明")
    private String explain;
    @Schema(description = "是否跳过答题")
    private String isJump;
    @Schema(description = "是否立即显示成绩")
    private String isAnswerShowScore;
    @Schema(description = "其他配置")
    private String otherConfiguration;
    @Schema(description = "题目信息")
    private List<TitleContentInfo> titleContentInfo;
    @Schema(description = "试卷状态")
    private String status;
    @Schema(description = "试卷版本号")
    private String paperVersionsCode;
    @Schema(description = "是否配置答题说明")
    private String isConfigurationExplain;
    @Schema(description = "是否配置答题时间")
    private String isConfigurationTime;
    @Schema(description = "推荐学习")
    private List<RecommendStudyReq> recommendStudyReqs;
    @Schema(description = "智能推荐学习数量")
    private Integer smartRecommendStudyNum;
    @Schema(description = "关联推荐学习")
    private String relevanceRecommendStudyType;
    @Schema(description = "题目模版")
    private String titleTemplateUrl;
    @Schema(description = "题目模版名称")
    private String titleTemplateName;
    @Schema(description = "是否配置用户身份")
    private String isConfigurationUserIdentity;
    @Schema(description = "身份信息")
    private List<IdentityInfo> voteIdentityInfos;
    @Schema(description = "归属分组")
    private String belongGroup;
    @Schema(description = "考试类型")
    private String testType;
    @Schema(description = "选题方式")
    private String chooseTitleType;
    @Schema(description = "选题数量")
    private Integer chooseTitleNum;
    @Schema(description = "小程序类目")
    private String miniCategory;
    @Schema(description = "海报配图")
    private String posterUrl;
}
