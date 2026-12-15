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
 *
 * </p>
 *
 * @author tdd
 * @since 2024-04-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_question_tracking_dtl")

public class QuestionTrackingDtlDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "问题名称")
    @TableField(value = "question_name")
    private String questionName;

    @Schema(description = "标记时间")
    @TableField(value = "flag_time")
    private LocalDateTime flagTime;

    @Schema(description = "标记人code")
    @TableField(value = "flag_customer_code")
    private String flagCustomerCode;

    @Schema(description = "标记人id")
    @TableField(value = "flag_customer_user_id")
    private Long flagCustomerUserId;

    @Schema(description = "状态")
    @TableField(value = "status")
    private String status;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    @Schema(description = "问题跟踪code")
    @TableField(value = "question_tracking_code")
    private String questionTrackingCode;

    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;
}
