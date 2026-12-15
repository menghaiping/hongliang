package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "客户消息订阅表视图")
public class CustomerMessageSubscriptionView {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "客户消息订阅表code", example = "code")
    private String code;

    @Schema(description = "客户编码", example = "customerCode")
    private String customerCode;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "最后操作时间")
    private LocalDateTime updateTime;

    @Schema(description = "消息类型", example = "messageType")
    private String messageType;

    @Schema(description = "发送状态", example = "sendStatus")
    private String sendStatus;

}
