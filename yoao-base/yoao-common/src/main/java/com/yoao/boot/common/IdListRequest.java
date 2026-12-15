package com.yoao.boot.common;

import com.yoao.boot.validation.IdListValue;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ID 集合查询请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "按ID集合查询请求")
public class IdListRequest extends BaseRequest {

    /**
     * ID列表。
     */
    @NotEmpty(message = "ID集合不能为空")
    @IdListValue
    @Schema(description = "ID集合", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> ids;
}
