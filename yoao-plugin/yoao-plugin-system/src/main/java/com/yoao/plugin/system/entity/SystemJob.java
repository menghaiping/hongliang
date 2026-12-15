package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_job")
@EqualsAndHashCode(callSuper = true)
public class SystemJob extends BaseEntity {

    @TableField("job_key")
    private String jobKey;

    @TableField("job_name")
    private String jobName;

    @TableField("cron_expression")
    private String cronExpression;

    @TableField("params")
    private String params;

    @TableField("status")
    private Integer status;

    @TableField("allow_concurrent")
    private Integer allowConcurrent;

    @TableField("last_run_time")
    private LocalDateTime lastRunTime;

    @TableField("last_success_time")
    private LocalDateTime lastSuccessTime;

    @TableField("last_error_message")
    private String lastErrorMessage;

    @TableField("remark")
    private String remark;
}
