package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.CodeListValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 应用客户端grantpermissions请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "应用客户端授权请求")
public class AppClientGrantPermissionsRequest extends BaseRequest {

    /**
     * ID。
     */
    @NotNull(message = "应用客户端ID不能为空")
    @IdValue
    @Schema(description = "应用客户端ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /**
     * ??????。
     */
    @CodeListValue
    @Schema(description = "权限编码列表")
    private List<String> permissionCodes;
}
