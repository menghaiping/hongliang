package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 调研问卷题目选项配置表
 * </p>
 *
 * @author tdd
 * @since 2026-05-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_survey_vote_dtl_option")
@Schema(description = "调研问卷题目选项配置表")
public class SurveyVoteDtlOptionDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @TableField(value = "title_code")
    private String titleCode;

    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "调研问卷编码")
    @TableField(value = "survey_vote_code")
    private String surveyVoteCode;

    @Schema(description = "调研问卷版本编码")
    @TableField(value = "survey_vote_versions_code")
    private String surveyVoteVersionsCode;

    @Schema(description = "题目选项编码")
    @TableField(value = "title_option_code")
    private String titleOptionCode;

    @Schema(description = "分值")
    @TableField(value = "score")
    private Integer score;

    @Schema(description = "是否勾选填空")
    @TableField(value = "is_fill")
    private String isFill;

}
