package com.yoao.boot.common;

import com.yoao.boot.validation.CodeListValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 编码集合查询请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "按编码集合查询请求")
public class CodeListCanNullRequest extends BaseRequest {

    /**
     * 业务编码集合。
     */
    @CodeListValue
    @Schema(description = "编码集合", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> codes;
}
