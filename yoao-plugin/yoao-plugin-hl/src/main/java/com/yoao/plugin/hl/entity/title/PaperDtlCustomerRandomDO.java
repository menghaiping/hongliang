package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 客户随机选题表
 * </p>
 *
 * @author tdd
 * @since 2026-06-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_paper_dtl_customer_random")
@Schema(description = "客户随机选题表")
public class PaperDtlCustomerRandomDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "试卷编码")
    @TableField(value = "paper_code")
    private String paperCode;

    @Schema(description = "试卷版本号")
    @TableField(value = "paper_versions_code")
    private String paperVersionsCode;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "题目版本号")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "客户id")
    @TableField(value = "customer_user_id")
    private Long customerUserId;

    @Schema(description = "客户回答试卷编码")
    @TableField(value = "paper_customer_code")
    private String paperCustomerCode;

    @Schema(description = "分值")
    @TableField(value = "score")
    private Integer score;

    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;
}
