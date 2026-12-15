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
 * @since 2024-03-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_vote_relevance")

public class VoteRelevanceDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "选项编码")
    @TableField(value = "option_code")
    private String optionCode;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "题目版本编码")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "关联题目编码")
    @TableField(value = "relevance_title_code")
    private String relevanceTitleCode;

    @Schema(description = "试卷编码")
    @TableField(value = "paper_code")
    private String paperCode;

    @Schema(description = "试卷版本编码")
    @TableField(value = "paper_versions_code")
    private String paperVersionsCode;

    @Schema(description = "是否直接结束")
    @TableField(value = "is_end")
    private String isEnd;
}
