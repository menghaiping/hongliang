package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Position save request")
public class PostSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "Position ID", example = "1")
    private Long id;

    @Schema(description = "Parent position ID", example = "0", defaultValue = "0")
    private Long parentId = 0L;

    @NotBlank
    @Schema(description = "Position name", example = "General Manager", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Sort order", example = "0", defaultValue = "0")
    private Integer sortOrder = 0;

    @FlagValue
    @Schema(description = "Status", example = "1", defaultValue = "1")
    private Integer status = 1;

    @Schema(description = "Remark", example = "Top-level position")
    private String remark;
}
