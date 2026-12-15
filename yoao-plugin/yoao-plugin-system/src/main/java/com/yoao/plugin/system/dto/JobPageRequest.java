package com.yoao.plugin.system.dto;

import com.yoao.boot.common.PageRequest;
import com.yoao.boot.validation.FlagValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "定时任务分页查询请求")
public class JobPageRequest extends PageRequest {

    @Schema(description = "任务标识", example = "system.config-refresh")
    private String jobKey;

    @Schema(description = "任务名称", example = "刷新运行时配置")
    private String jobName;

    @FlagValue
    @Schema(description = "状态，0停用，1启用", example = "1")
    private Integer status;
}
