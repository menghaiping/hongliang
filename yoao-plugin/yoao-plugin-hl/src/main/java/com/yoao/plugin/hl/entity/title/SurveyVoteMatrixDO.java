package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 调研问卷矩阵表
 * </p>
 *
 * @author tdd
 * @since 2026-05-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_survey_vote_matrix")
@Schema(description = "调研问卷矩阵表")
public class SurveyVoteMatrixDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "矩阵编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "调研问卷编码")
    @TableField(value = "survey_vote_code")
    private String surveyVoteCode;

    @Schema(description = "调研问卷版本号")
    @TableField(value = "survey_vote_versions_code")
    private String surveyVoteVersionsCode;

    @Schema(description = "矩阵问题")
    @TableField(value = "matrix_question")
    private String matrixQuestion;

    @Schema(description = "矩阵排序")
    @TableField(value = "matrix_sort")
    private Integer matrixSort;

    @Schema(description = "归属页编码")
    @TableField(value = "belong_page_code")
    private String belongPageCode;

}
