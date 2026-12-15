package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 订单-音视频权益
 * </p>
 *
 * @author xl
 * @since 2020-12-23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_customer_online_study")
@Tag(name="CustomerOnlineStudyDO对象", description="订单-音视频权益")
public class CustomerOnlineStudyEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "购买人用户ID")
    @TableField(value = "buyer_customer_user_id")
    private Long buyerCustomerUserId;

    @Schema(description = "购买人code")
    @TableField(value = "buyer_customer_code")
    private String buyerCustomerCode;

    @Schema(description = "权益人用户ID")
    @TableField(value = "equity_customer_user_id")
    private Long equityCustomerUserId;

    @Schema(description = "权益人客户编号")
    @TableField(value = "equity_customer_code")
    private String equityCustomerCode;

    @Schema(description = "线上学习编号")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;
    @Schema(description = "线上学习标题")
    @TableField(value = "online_study_title")
    private String onlineStudyTitle;

    @Schema(description = "线上学习简称")
    @TableField(value = "online_study_name")
    private String onlineStudyName;

    @Schema(description = "字典是否有有效期")
    @TableField(value = "is_equity_expire")
    private String isEquityExpire;

    @Schema(description = "权益开始日期")
    @TableField(value = "equity_start_date")
    private LocalDateTime equityStartDate;

    @Schema(description = "权益结束日期")
    @TableField(value = "equity_end_date")
    private LocalDateTime equityEndDate;

    @Schema(description = "字典状态待激活、激活、过期、已转赠")
    @TableField(value = "status")
    private String status;

    @Schema(description = "字典新购")
    @TableField(value = "equity_source_type")
    private String equitySourceType;

    @Schema(description = "如订单编号")
    @TableField(value = "equity_source_code")
    private String equitySourceCode;

    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private Long createBy;

    @Schema(description = "最后操作人")
    @TableField(value = "update_by")
    private Long updateBy;

    @Schema(description = "订单明细编号")
    @TableField(value = "order_dtl_code")
    private String orderDtlCode;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

}
