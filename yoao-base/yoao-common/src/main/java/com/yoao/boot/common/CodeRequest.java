package com.yoao.boot.common;

import com.yoao.boot.validation.CodeValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 单个编码查询请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "按编码查询请求")
public class CodeRequest extends BaseRequest {

    /**
     * 编码。
     */
    @NotBlank(message = "编码不能为空")
    //@CodeValue
    @Schema(description = "业务编码", example = "100000000000000001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
}
