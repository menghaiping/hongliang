package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.IdRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;

/**
 * @ClassName ReadingSoundtrackUpdateStatusRequest
 * @Author CYS
 * @Date 2026/7/23 18:07
 * @Description
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读配乐状态更新请求")
public class ReadingSoundtrackUpdateStatusRequest extends IdRequest {

    @NotBlank
    @Schema(description = "状态，父code：common_status")
    private String status;
}
