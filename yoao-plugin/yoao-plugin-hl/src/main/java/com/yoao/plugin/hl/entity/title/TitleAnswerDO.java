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
 * @since 2023-12-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_title_answer")

public class TitleAnswerDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @TableField(value = "answer")
    private String answer;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "答案排序")
    @TableField(value = "answer_sort")
    private Integer answerSort;
}
