package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 推送作业消息给客户
 * </p>
 *
 * @author tdd
 * @since 2025-06-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_customer_push_his")
@Schema(description = "推送作业消息给客户")
public class CustomerPushHisDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "业务类型")
    @TableField(value = "type")
    private String type;

    @Schema(description = "作业版本号")
    @TableField(value = "versions_code")
    private String versionsCode;

    @Schema(description = "题目版本编码")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;
}
