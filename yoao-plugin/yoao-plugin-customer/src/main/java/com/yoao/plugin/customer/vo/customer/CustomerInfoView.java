package com.yoao.plugin.customer.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "客户信息表视图")
public class CustomerInfoView {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "code", example = "code")
    private String code;

    @Schema(description = "国家", example = "country")
    private String country;

    @Schema(description = "省", example = "province")
    private String province;

    @Schema(description = "市", example = "city")
    private String city;

    @Schema(description = "区", example = "district")
    private String district;

    @Schema(description = "详细地址", example = "detailAddress")
    private String detailAddress;

    @Schema(description = "create_time")
    private LocalDateTime createTime;

    @Schema(description = "update_time")
    private LocalDateTime updateTime;

    @Schema(description = "create_by")
    private Long createBy;

    @Schema(description = "update_by")
    private Long updateBy;

    @Schema(description = "客户code", example = "customerCode")
    private String customerCode;

}
