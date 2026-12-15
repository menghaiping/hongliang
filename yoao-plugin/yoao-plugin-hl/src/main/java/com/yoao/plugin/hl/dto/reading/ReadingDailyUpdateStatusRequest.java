package com.yoao.plugin.hl.dto.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;

/**
 * @ClassName ReadingDailyUpdateStatusRequest
 * @Author CYS
 * @Date 2026/7/21 16:26
 * @Description
 **/

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "能量朗读每日一读更新状态请求")
public class ReadingDailyUpdateStatusRequest extends ReadingDailyKeyRequest {

    @NotBlank
    @Schema(description = "状态,父code ：common_status")
    private String status;
}
