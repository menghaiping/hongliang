package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 调研问卷分页明细表
 * </p>
 *
 * @author tdd
 * @since 2026-05-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_survey_vote_page")
@Schema(description = "调研问卷分页明细表")
public class SurveyVotePageDO extends BaseEntity {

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

    @Schema(description = "问题说明")
    @TableField(value = "explain")
    private String explain;

    @Schema(description = "页码序号")
    @TableField(value = "page_sort")
    private Integer pageSort;

}
