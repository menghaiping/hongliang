package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.CodeValue;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "定时任务保存请求")
public class JobSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "任务ID，更新时必填", example = "1")
    private Long id;

    @NotBlank
    @CodeValue
    @Schema(description = "任务标识，必须对应已注册的 JobHandler", example = "system.config-refresh", requiredMode = Schema.RequiredMode.REQUIRED)
    private String jobKey;

    @NotBlank
    @Schema(description = "任务名称", example = "刷新运行时配置", requiredMode = Schema.RequiredMode.REQUIRED)
    private String jobName;

    @NotBlank
    @Schema(description = "cron 表达式", example = "0 */5 * * * ?", requiredMode = Schema.RequiredMode.REQUIRED)
    private String cronExpression;

    @Schema(description = "任务参数，建议使用 JSON 字符串", example = "{}")
    private String params;

    @FlagValue
    @Schema(description = "状态，0停用，1启用", example = "1", defaultValue = "1")
    private Integer status = 1;

    @FlagValue
    @Schema(description = "是否允许并发执行，0否，1是", example = "0", defaultValue = "0")
    private Integer allowConcurrent = 0;

    @Schema(description = "备注")
    private String remark;
}
