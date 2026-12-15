package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 调研问卷明细表
 * </p>
 *
 * @author tdd
 * @since 2026-05-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_survey_vote_dtl")
@Schema(description = "调研问卷明细表")
public class SurveyVoteDtlDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "调研问卷编码")
    @TableField(value = "survey_vote_code")
    private String surveyVoteCode;

    @Schema(description = "调研问卷版本号")
    @TableField(value = "survey_vote_versions_code")
    private String surveyVoteVersionsCode;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "题目版本号")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "归属矩阵编码")
    @TableField(value = "belong_matrix_code")
    private String belongMatrixCode;

    @Schema(description = "题目排序")
    @TableField(value = "title_sort")
    private Integer titleSort;

    @Schema(description = "核算类型")
    @TableField(value = "calculate_type")
    private String calculateType;

    @Schema(description = "每行多少选项")
    @TableField(value = "line_options_num")
    private Integer lineOptionsNum;

    @Schema(description = "选项填空")
    @TableField(value = "option_fill")
    private String optionFill;

    @Schema(description = "是否必答")
    @TableField(value = "required_answer")
    private String requiredAnswer;

    @Schema(description = "题目选择数量")
    @TableField(value = "title_option_num")
    private Integer titleOptionNum;

    @Schema(description = "题目满分")
    @TableField(value = "title_full_mark")
    private Long titleFullMark;

    @Schema(description = "文本行类型")
    @TableField(value = "line_text")
    private String lineText;

    @Schema(description = "是否设置提示语")
    @TableField(value = "is_set_prompt")
    private String isSetPrompt;

    @Schema(description = "提示语")
    @TableField(value = "prompt")
    private String prompt;

    @Schema(description = "答题方式")
    @TableField(value = "answer_way")
    private String answerWay;

    @Schema(description = "归属页编码")
    @TableField(value = "belong_page_code")
    private String belongPageCode;

}
