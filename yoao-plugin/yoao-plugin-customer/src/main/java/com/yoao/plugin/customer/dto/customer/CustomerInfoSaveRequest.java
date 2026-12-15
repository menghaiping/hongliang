package com.yoao.plugin.customer.dto.customer;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户信息表保存请求")
public class CustomerInfoSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "id", example = "1")
    private Long id;

    @Schema(description = "code")
    private String code;

    @Schema(description = "国家")
    private String country;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "区")
    private String district;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "客户code")
    private String customerCode;

}
