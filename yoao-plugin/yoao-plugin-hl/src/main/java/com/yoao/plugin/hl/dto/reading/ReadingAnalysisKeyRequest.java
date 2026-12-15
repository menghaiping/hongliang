package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读音频解析数据表保存")
public class ReadingAnalysisKeyRequest extends BaseRequest {

    @NotNull
    @IdValue
    @Schema(description = "id", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

}
