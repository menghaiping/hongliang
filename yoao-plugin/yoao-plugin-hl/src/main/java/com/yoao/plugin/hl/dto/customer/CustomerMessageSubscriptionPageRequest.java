package com.yoao.plugin.hl.dto.customer;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户消息订阅表分页请求")
public class CustomerMessageSubscriptionPageRequest extends PageRequest {

    @Schema(description = "客户消息订阅表code")
    private String code;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "消息类型")
    private String messageType;

    @Schema(description = "发送状态")
    private String sendStatus;

}
