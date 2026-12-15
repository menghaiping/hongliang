package com.yoao.plugin.customer.dto.customer;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户地址信息表保存请求")
public class CustomerAddressSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "id", example = "1")
    private Long id;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "客户ID")
    private Long customerUserId;

    @Schema(description = "客户customerCode")
    private String customerCode;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "手机国际区号")
    private String mobileAreaEncode;

    @Schema(description = "联系地址国家名称")
    private String countryName;

    @Schema(description = "联系地址国家")
    private String countryCode;

    @Schema(description = "联系地址省名称")
    private String provinceName;

    @Schema(description = "联系地址省")
    private String provinceCode;

    @Schema(description = "联系地址市名称")
    private String cityName;

    @Schema(description = "联系地址市")
    private String cityCode;

    @Schema(description = "联系地址区名称")
    private String districtName;

    @Schema(description = "联系地址区")
    private String districtCode;

    @Schema(description = "联系人手机号")
    private String contactMobile;

    @Schema(description = "街道地址")
    private String address;

    @Schema(description = "邮政编码")
    private String postalCode;

    @Schema(description = "是否默认")
    private String isDefault;

}
