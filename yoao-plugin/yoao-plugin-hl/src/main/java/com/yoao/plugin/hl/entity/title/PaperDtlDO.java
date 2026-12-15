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
@TableName("t_paper_dtl")

public class PaperDtlDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "试卷编码")
    @TableField(value = "paper_code")
    private String paperCode;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "题目版本号")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "分值")
    @TableField(value = "score")
    private Integer score;

    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

    @Schema(description = "试卷版本号")
    @TableField(value = "paper_versions_code")
    private String paperVersionsCode;

    @Schema(description = "问卷选择数量")
    @TableField(value = "vote_option_num")
    private Integer voteOptionNum;

    @Schema(description = "交换体编码")
    @TableField(value = "exchange_code")
    private String exchangeCode;

}
