package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 调研问卷版本表
 * </p>
 *
 * @author tdd
 * @since 2026-05-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_survey_vote_versions")
@Schema(description = "调研问卷版本表")
public class SurveyVoteVersionsDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "问卷编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "问卷名称")
    @TableField(value = "vote_name")
    private String voteName;

    @Schema(description = "问卷编码")
    @TableField(value = "survey_vote_code")
    private String surveyVoteCode;

    @Schema(description = "状态")
    @TableField(value = "status")
    private String status;

    @Schema(description = "是否支持重新投票")
    @TableField(value = "is_again_vote")
    private String isAgainVote;

    @Schema(description = "题目显示")
    @TableField(value = "title_show")
    private String titleShow;

    @Schema(description = "投票结果")
    @TableField(value = "vote_result")
    private String voteResult;

    @Schema(description = "结果显示内容")
    @TableField(value = "vote_result_show")
    private String voteResultShow;

    @Schema(description = "是否配置用户身份")
    @TableField(value = "is_configuration_user_identity")
    private String isConfigurationUserIdentity;

    @Schema(description = "海报配图")
    @TableField(value = "poster_url")
    private String posterUrl;

    @Schema(description = "是否跳转")
    @TableField(value = "is_skip")
    private String isSkip;

    @Schema(description = "是否生成报告")
    @TableField(value = "is_general_report")
    private String isGeneralReport;

    @Schema(description = "分析维度/标准")
    @TableField(value = "report_analyse")
    private String reportAnalyse;

    @Schema(description = "推送报告")
    @TableField(value = "report_push")
    private String reportPush;

    @Schema(description = "附件链接")
    @TableField(value = "file_url")
    private String fileUrl;

    @Schema(description = "附件名称")
    @TableField(value = "file_name")
    private String fileName;

    @Schema(description = "小程序类目")
    @TableField(value = "mini_category")
    private String miniCategory;
}
