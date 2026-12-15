package com.yoao.plugin.customer.dto.mobile;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 移动端-我的客户（推广拉新）分页请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "移动端-我的客户（推广拉新）分页请求")
public class MobileCustomerReferralRequest extends PageRequest {

    @Schema(description = "客户阶段: all/fans/clue/opportunity/deal/repurchase，默认 all", example = "all")
    private String stage;

    @Schema(description = "时间范围: all/today/yesterday/last7days/custom，默认 all", example = "all")
    private String timeRange;

    @Schema(description = "自定义开始时间戳(毫秒)", example = "1724428800000")
    private Long startTimeStamp;

    @Schema(description = "自定义结束时间戳(毫秒)", example = "1724515200000")
    private Long endTimeStamp;

    @Schema(description = "搜索关键词(姓名/手机号)", example = "李晓晓")
    private String keyword;
}
