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
 * @since 2024-04-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_question_tracking")

public class QuestionTrackingDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "客户id")
    @TableField(value = "customer_user_id")
    private Long customerUserId;

    @Schema(description = "状态")
    @TableField(value = "status")
    private String status;

    @Schema(description = "分享人编码")
    @TableField(value = "share_customer_code")
    private String shareCustomerCode;

    @Schema(description = "分享人id")
    @TableField(value = "share_customer_user_id")
    private Long shareCustomerUserId;

    @Schema(description = "完善信息")
    @TableField(value = "remark")
    private String remark;

    @Schema(description = "入口编码")
    @TableField(value = "entrance_code")
    private String entranceCode;

    @Schema(description = "入口来源")
    @TableField(value = "entrance_source")
    private String entranceSource;
}
