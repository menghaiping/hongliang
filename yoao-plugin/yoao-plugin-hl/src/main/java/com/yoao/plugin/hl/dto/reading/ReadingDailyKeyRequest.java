package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读每日一读key请求")
public class ReadingDailyKeyRequest extends BaseRequest {

    @NotNull
    @IdValue
    @Schema(description = "主键", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

}
