package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "定时任务 cron 更新请求")
public class JobCronUpdateRequest extends BaseRequest {

    @IdValue
    @Schema(description = "任务ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @NotBlank
    @Schema(description = "cron 表达式", example = "0 */10 * * * ?", requiredMode = Schema.RequiredMode.REQUIRED)
    private String cronExpression;
}
