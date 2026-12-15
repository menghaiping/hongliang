package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 客户调研问卷题目答案表
 * </p>
 *
 * @author tdd
 * @since 2026-05-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_survey_vote_customer_answer")
@Schema(description = "客户调研问卷题目答案表")
public class SurveyVoteCustomerAnswerDO extends BaseEntity {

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

    @Schema(description = "客户答案(内容、选项code)")
    @TableField(value = "customer_answer")
    private String customerAnswer;

    @Schema(description = "填空内容")
    @TableField(value = "fill_content")
    private String fillContent;
}
