package com.yoao.plugin.customer.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "客户地址信息表视图")
public class CustomerAddressView {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "编码", example = "code")
    private String code;

    @Schema(description = "客户ID")
    private Long customerUserId;

    @Schema(description = "客户customerCode", example = "customerCode")
    private String customerCode;

    @Schema(description = "联系人", example = "contactName")
    private String contactName;

    @Schema(description = "手机国际区号", example = "mobileAreaEncode")
    private String mobileAreaEncode;

    @Schema(description = "联系地址国家名称", example = "countryName")
    private String countryName;

    @Schema(description = "联系地址国家", example = "countryCode")
    private String countryCode;

    @Schema(description = "联系地址省名称", example = "provinceName")
    private String provinceName;

    @Schema(description = "联系地址省", example = "provinceCode")
    private String provinceCode;

    @Schema(description = "联系地址市名称", example = "cityName")
    private String cityName;

    @Schema(description = "联系地址市", example = "cityCode")
    private String cityCode;

    @Schema(description = "联系地址区名称", example = "districtName")
    private String districtName;

    @Schema(description = "联系地址区", example = "districtCode")
    private String districtCode;

    @Schema(description = "联系人手机号", example = "contactMobile")
    private String contactMobile;

    @Schema(description = "街道地址", example = "address")
    private String address;

    @Schema(description = "邮政编码", example = "postalCode")
    private String postalCode;

    @Schema(description = "是否默认", example = "isDefault")
    private String isDefault;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "最后操作时间")
    private LocalDateTime updateTime;

}
