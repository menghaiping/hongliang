package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @author tdd
 * @data 2026/9/10 19:17
 */
@Data
@Schema(description = "获取客户信息返回参数")
public class GetCustomerKeyInfoFeignResp implements Serializable {
    @Schema(description = "客户ID")
    private Long customerId;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户电话")
    private String phone;
    @Schema(description = "客户头像")
    private String headImg;
}
