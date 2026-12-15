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
 * @since 2023-12-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_title_versions")

public class TitleVersionsDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "版本号")
    @TableField(value = "code")
    private String code;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "题干")
    @TableField(value = "title_stem_name")
    private String titleStemName;

    @Schema(description = "题型")
    @TableField(value = "title_type")
    private String titleType;

    @Schema(description = "解析")
    @TableField(value = "analysis")
    private String analysis;

    @Schema(description = "核心关键词")
    @TableField(value = "kernel_keyword")
    private String kernelKeyword;

    @Schema(description = "题目答案导入模版")
    @TableField(value = "title_excel_url")
    private String titleExcelUrl;

    @Schema(description = "题目答案导入模版名称")
    @TableField(value = "title_excel_name")
    private String titleExcelName;

    @Schema(description = "智能推荐学习数量")
    @TableField(value = "smart_recommend_study_num")
    private Integer smartRecommendStudyNum;

    @Schema(description = "填空题类型")
    @TableField(value = "fill_title_type")
    private String fillTitleType;

    @Schema(description = "答案是否固定")
    @TableField(value = "answer_is_fixation")
    private String answerIsFixation;

    @Schema(description = "得分标准")
    @TableField(value = "score_standard")
    private Integer scoreStandard;

    @Schema(description = "归属分组")
    @TableField(value = "belong_group")
    private String belongGroup;
}
