package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 *
 * </p>
 *
 * @author tdd
 * @since 2024-01-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_paper_versions")

public class PaperVersionsDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "试卷版本编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "试卷名称")
    @TableField(value = "paper_name")
    private String paperName;

    @Schema(description = "是否展示答题说明")
    @TableField(value = "explain")
    private String explain;

    @Schema(description = "题目显示（分不分页）")
    @TableField(value = "title_show")
    private String titleShow;

    @Schema(description = "答题时间")
    @TableField(value = "answer_time")
    private Long answerTime;

    @Schema(description = "是否立即显示答题成绩")
    @TableField(value = "is_answer_show_score")
    private String isAnswerShowScore;

    @Schema(description = "是否跳过答题")
    @TableField(value = "is_jump")
    private String isJump;

    @Schema(description = "是否支持重新答题")
    @TableField(value = "is_again_answer")
    private String isAgainAnswer;

    @Schema(description = "分值")
    @TableField(value = "score")
    private Integer score;

    @Schema(description = "状态")
    @TableField(value = "status")
    private String status;

    @Schema(description = "其他配置")
    @TableField(value = "other_configuration")
    private String otherConfiguration;

    @Schema(description = "是否配置答题说明")
    @TableField(value = "is_configuration_explain")
    private String isConfigurationExplain;

    @Schema(description = "是否配置答题时间")
    @TableField(value = "is_configuration_time")
    private String isConfigurationTime;

    @Schema(description = "试卷编码")
    @TableField(value = "paper_code")
    private String paperCode;

    @Schema(description = "关联推荐学习")
    @TableField(value = "relevance_recommend_study_type")
    private String relevanceRecommendStudyType;

    @Schema(description = "智能推荐学习数量")
    @TableField(value = "smart_recommend_study_num")
    private Integer smartRecommendStudyNum;

    @Schema(description = "题目模版")
    @TableField(value = "title_template_url")
    private String titleTemplateUrl;

    @Schema(description = "题目模版名称")
    @TableField(value = "title_template_name")
    private String titleTemplateName;

    @Schema(description = "是否配置用户身份")
    @TableField(value = "is_configuration_user_identity")
    private String isConfigurationUserIdentity;

    @Schema(description = "归属分组")
    @TableField(value = "belong_group")
    private String belongGroup;

    @Schema(description = "考试类型")
    @TableField(value = "test_type")
    private String testType;

    @Schema(description = "选题方式")
    @TableField(value = "choose_title_type")
    private String chooseTitleType;

    @Schema(description = "选题数量")
    @TableField(value = "choose_title_num")
    private Integer chooseTitleNum;

    @Schema(description = "小程序类目")
    @TableField(value = "mini_category")
    private String miniCategory;

    @Schema(description = "海报配图")
    @TableField(value = "poster_url")
    private String posterUrl;
}
