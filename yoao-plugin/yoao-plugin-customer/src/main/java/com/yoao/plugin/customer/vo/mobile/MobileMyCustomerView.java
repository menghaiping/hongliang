package com.yoao.plugin.customer.vo.mobile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 移动端-我的客户列表项。
 */
@Data
@Schema(description = "移动端-我的客户列表项")
public class MobileMyCustomerView {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "头像地址")
    private String headImg;

    @Schema(description = "手机号(脱敏)")
    private String phone;

    @Schema(description = "累计消费金额(元)")
    private BigDecimal totalSpendAmount;

    @Schema(description = "客户阶段")
    private String stage;

    @Schema(description = "客户阶段名称")
    private String stageName;

    @Schema(description = "注册时间")
    private LocalDateTime registerTime;
}
