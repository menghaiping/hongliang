package com.yoao.plugin.customer.vo.customer;

import com.yoao.plugin.customer.vo.mobile.MobileCustomerProfileView;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "移动端客户详情视图")
public class UaCustomerInfoView extends MobileCustomerProfileView {

    @Schema(description = "性别字典", example = "male")
    private String gender;

    @Schema(description = "性别字典值", example = "男")
    private String genderName;

    @Schema(description = "生日", example = "2005-01-15")
    private LocalDate birthday;

    @Schema(description = "居住地址", example = "江苏省苏州市工业园区金鸡湖大道88号")
    private String detailAddress;

    @Schema(description = "国家")
    private String country;

    @Schema(description = "国家名称")
    private String countryName;

    @Schema(description = "省")
    private String province;

    @Schema(description = "省名称")
    private String provinceName;

    @Schema(description = "市")
    private String city;

    @Schema(description = "市名称")
    private String cityName;

    @Schema(description = "区")
    private String district;

    @Schema(description = "区名称")
    private String districtName;

    @Schema(description = "所属校区")
    private String belongCampus;

    @Schema(description = "校区编号")
    private String campusCode;

    @Schema(description = "校区名称")
    private String campusName;


}
