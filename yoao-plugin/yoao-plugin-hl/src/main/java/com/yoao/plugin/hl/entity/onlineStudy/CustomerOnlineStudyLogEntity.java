package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 客户线上学习操作日志
 * </p>
 *
 * @since 2026-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_customer_online_study_log")
@Tag(name = "CustomerOnlineStudyLogDO对象", description = "客户线上学习操作日志")
public class CustomerOnlineStudyLogEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "权益人用户ID")
    @TableField(value = "equity_customer_user_id")
    private Long equityCustomerUserId;

    @Schema(description = "权益人客户编号")
    @TableField(value = "equity_customer_code")
    private String equityCustomerCode;

    @Schema(description = "线上学习编号")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "操作类型")
    @TableField(value = "operation_type")
    private String operationType;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

}
