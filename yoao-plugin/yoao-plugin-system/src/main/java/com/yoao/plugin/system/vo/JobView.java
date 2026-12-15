package com.yoao.plugin.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "定时任务视图")
public class JobView {

    @Schema(description = "任务ID", example = "1")
    private Long id;

    @Schema(description = "任务标识", example = "system.config-refresh")
    private String jobKey;

    @Schema(description = "任务名称", example = "刷新运行时配置")
    private String jobName;

    @Schema(description = "cron 表达式", example = "0 */5 * * * ?")
    private String cronExpression;

    @Schema(description = "任务参数")
    private String params;

    @Schema(description = "状态，0停用，1启用", example = "1")
    private Integer status;

    @Schema(description = "是否允许并发执行，0否，1是", example = "0")
    private Integer allowConcurrent;

    @Schema(description = "当前是否已注册到调度器")
    private Boolean scheduled;

    @Schema(description = "上次触发时间")
    private LocalDateTime lastRunTime;

    @Schema(description = "上次成功时间")
    private LocalDateTime lastSuccessTime;

    @Schema(description = "上次错误信息")
    private String lastErrorMessage;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
