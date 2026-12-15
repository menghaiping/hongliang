package com.yoao.plugin.system.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * broadcast请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "WebSocket 广播请求")
public class BroadcastRequest extends BaseRequest {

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
