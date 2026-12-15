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
 * 客户归属
 * </p>
 *
 * @author tdd
 * @since 2024-12-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_customer_belong")
@Schema(description = "客户归属")
public class CustomerBelongDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "用户ID")
    @TableField(value = "customer_user_id")
    private Long customerUserId;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "商户编号")
    @TableField(value = "merchant_code")
    private String merchantCode;

    @Schema(description = "归属业务类型编号销售、服务、共学")
    @TableField(value = "business_belong_code")
    private String businessBelongCode;

    @Schema(description = "归属人员编码")
    @TableField(value = "belong_employee_code")
    private String belongEmployeeCode;

    @Schema(description = "归属人员名称")
    @TableField(value = "belong_employee_name")
    private String belongEmployeeName;

    @Schema(description = "字典锁定类型未锁定、临时锁定、永久锁定")
    @TableField(value = "belong_lock_status")
    private String belongLockStatus;

    @Schema(description = "锁定开始时间")
    @TableField(value = "lock_start_time")
    private LocalDateTime lockStartTime;

    @Schema(description = "锁定结束时间")
    @TableField(value = "lock_end_time")
    private LocalDateTime lockEndTime;

    @Schema(description = "大类")
    @TableField(value = "first_classify_code")
    private String firstClassifyCode;

    @Schema(description = "中类")
    @TableField(value = "second_classify_code")
    private String secondClassifyCode;

    @Schema(description = "小类")
    @TableField(value = "three_classify_code")
    private String threeClassifyCode;

    @Schema(description = "锁定过期操作类型")
    @TableField(value = "lock_expire_operate_type")
    private String lockExpireOperateType;

    @Schema(description = "锁定过期来源编码")
    @TableField(value = "lock_expire_source_code")
    private String lockExpireSourceCode;

    @TableField(value = "remarks")
    private String remarks;

}
