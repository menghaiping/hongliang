package com.yoao.boot.common;

import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 单个 ID 查询请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "按ID查询请求")
public class IdRequest extends BaseRequest {

    /**
     * 业务主键 ID。
     */
    @NotNull(message = "ID不能为空")
    @IdValue
    @Schema(description = "主键ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
}
