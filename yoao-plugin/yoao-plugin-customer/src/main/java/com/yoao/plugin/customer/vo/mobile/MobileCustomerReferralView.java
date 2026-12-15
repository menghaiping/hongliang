package com.yoao.plugin.customer.vo.mobile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 移动端-我的客户（推广拉新）列表项。
 * <p>当前客户直接推荐的客户列表。</p>
 */
@Data
@Schema(description = "移动端-我的客户（推广拉新）列表项")
public class MobileCustomerReferralView {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "客户姓名")
    private String customerName;

    @Schema(description = "手机号(脱敏)")
    private String phone;

    @Schema(description = "头像")
    private String headImg;

    @Schema(description = "客户阶段")
    private String stage;

    @Schema(description = "客户阶段名称")
    private String stageName;

    @Schema(description = "认证时间")
    private LocalDateTime authTime;

    @Schema(description = "注册时间")
    private LocalDateTime registerTime;

    @Schema(description = "拉新方式(分享渠道)")
    private String promotionType;

    @Schema(description = "拉新方式名称")
    private String promotionTypeName;

    @Schema(description = "分享时间")
    private LocalDateTime shareTime;

    @Schema(description = "累计消费金额(元)")
    private BigDecimal actualConsumeAmount;

    @Schema(description = "首次消费时间")
    private LocalDateTime firstConsumeTime;

    @Schema(description = "最近消费时间")
    private LocalDateTime lastConsumeTime;
}
