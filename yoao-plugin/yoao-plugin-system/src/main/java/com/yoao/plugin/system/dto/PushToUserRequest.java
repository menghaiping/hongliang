package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * pushto用户请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "WebSocket 单用户推送请求")
public class PushToUserRequest extends BaseRequest {

    /**
     * 用户ID。
     */
    @NotNull(message = "用户ID不能为空")
    @IdValue
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    /**
     * 类型。
     */
    @NotBlank(message = "消息类型不能为空")
    @Schema(description = "消息类型", example = "notice", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    /**
     * 载荷数据。
     */
    @Schema(description = "消息体")
    private Object payload;
}
