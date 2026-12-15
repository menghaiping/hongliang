package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdListValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色grantmenus请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色菜单授权请求")
public class RoleGrantMenusRequest extends BaseRequest {

    /**
     * ID。
     */
    @NotNull(message = "角色ID不能为空")
    @IdValue
    @Schema(description = "角色ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /**
     * 菜单ID列表。
     */
    @IdListValue
    @Schema(description = "菜单ID列表")
    private List<Long> menuIds;
}
