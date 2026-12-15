package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 客户调研问卷
 * </p>
 *
 * @author tdd
 * @since 2026-05-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_survey_vote_customer")
@Schema(description = "客户调研问卷")
public class SurveyVoteCustomerDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "调研问卷编码")
    @TableField(value = "survey_vote_code")
    private String surveyVoteCode;

    @Schema(description = "调研问卷版本号")
    @TableField(value = "survey_vote_versions_code")
    private String surveyVoteVersionsCode;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "客户id")
    @TableField(value = "customer_user_id")
    private Long customerUserId;

    @Schema(description = "分值")
    @TableField(value = "score")
    private Integer score;

    @Schema(description = "提交时间")
    @TableField(value = "submit_time")
    private LocalDateTime submitTime;

    @Schema(description = "是否提交")
    @TableField(value = "is_submit")
    private String isSubmit;

    @Schema(description = "答题入口编码")
    @TableField(value = "entrance_code")
    private String entranceCode;

    @Schema(description = "答题入口来源")
    @TableField(value = "entrance_source")
    private String entranceSource;

    @Schema(description = "分享人编码")
    @TableField(value = "share_customer_code")
    private String shareCustomerCode;

    @Schema(description = "分享人id")
    @TableField(value = "share_customer_user_id")
    private Long shareCustomerUserId;

    @Schema(description = "答题用时")
    @TableField(value = "user_time")
    private Long userTime;

    @Schema(description = "系统终端编码")
    @TableField(value = "terminal_code")
    private String terminalCode;
}
