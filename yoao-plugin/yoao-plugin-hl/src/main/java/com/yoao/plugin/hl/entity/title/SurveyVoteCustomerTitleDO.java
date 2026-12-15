package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 客户回答调研问卷的题目信息表
 * </p>
 *
 * @author tdd
 * @since 2026-06-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_survey_vote_customer_title")
@Schema(description = "客户回答调研问卷的题目信息表")
public class SurveyVoteCustomerTitleDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "客户调研问卷编码")
    @TableField(value = "survey_vote_customer_code")
    private String surveyVoteCustomerCode;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "题目版本号")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "是否使用了AI")
    @TableField(value = "is_user_ai")
    private String isUserAi;

    @Schema(description = "AI生成的内容")
    @TableField(value = "ai_generated_content")
    private String aiGeneratedContent;

}
