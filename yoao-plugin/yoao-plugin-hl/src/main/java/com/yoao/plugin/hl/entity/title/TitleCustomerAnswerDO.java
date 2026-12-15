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
 * @since 2024-01-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_title_customer_answer")

public class TitleCustomerAnswerDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @TableField(value = "paper_customer_code")
    private String paperCustomerCode;

    @TableField(value = "answer")
    private String answer;

    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "客户id")
    @TableField(value = "customer_user_id")
    private Long customerUserId;

    @Schema(description = "试卷编码")
    @TableField(value = "paper_code")
    private String paperCode;

    @Schema(description = "题目版本号")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "试卷版本号")
    @TableField(value = "paper_versions_code")
    private String paperVersionsCode;

    @Schema(description = "答案排序")
    @TableField(value = "answer_sort")
    private Integer answerSort;

    @Schema(description = "流程图的字")
    @TableField(value = "flow_text")
    private String flowText;

    @Schema(description = "流程图的图")
    @TableField(value = "flow_img")
    private String flowImg;

    @Schema(description = "导入客户答案")
    @TableField(value = "customer_excel_url")
    private String customerExcelUrl;

//    @Schema(description = "附件")
//    @TableField(value = "annex_url")
//    private String annexUrl;
}
