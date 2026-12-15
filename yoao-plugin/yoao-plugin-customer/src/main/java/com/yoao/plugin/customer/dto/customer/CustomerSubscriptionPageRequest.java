package com.yoao.plugin.customer.dto.customer;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户订阅分页请求")
public class CustomerSubscriptionPageRequest extends PageRequest {

    @Schema(description = "客户编码", example = "customer_001")
    private String customerCode;

    @Schema(description = "提供方", example = "wechat")
    private String provider;

    @Schema(description = "平台", example = "wechat_mini_program")
    private String platform;

    @Schema(description = "来源", example = "miniapp")
    private String source;

    @Schema(description = "openid", example = "oAbc123")
    private String openid;

    @Schema(description = "unionId", example = "union_123")
    private String unionId;

    @Schema(description = "手机号", example = "13800138000")
    private String phoneNumber;
}
