package com.yoao.boot.common;

import com.yoao.boot.validation.CodeListValue;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 编码集合查询请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "按编码集合查询请求")
public class CodeListRequest extends BaseRequest {

    /**
     * 业务编码集合。
     */
    @NotEmpty(message = "编码集合不能为空")
    @CodeListValue
    @Schema(description = "编码集合", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> codes;
}
