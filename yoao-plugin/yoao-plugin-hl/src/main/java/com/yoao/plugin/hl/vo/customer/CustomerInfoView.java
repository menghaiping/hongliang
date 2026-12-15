package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "移动端客户详情视图")
public class CustomerInfoView {

    @Schema(description = "客户ID", example = "1")
    private Long id;

    @Schema(description = "客户编码/学员ID", example = "S0000001")
    private String code;

    @Schema(description = "头像", example = "https://img.alicdn.com/tfs/TB1.X5qhkSWBuoni1zjXXXfKVXa-200-200.png")
    private String headImg;

    @Schema(description = "姓名", example = "胡小莉")
    private String name;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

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

    @Schema(description = "国家")
    private String countryName;

    @Schema(description = "省")
    private String province;

    @Schema(description = "省")
    private String provinceName;

    @Schema(description = "市")
    private String city;

    @Schema(description = "市")
    private String cityName;

    @Schema(description = "区")
    private String district;

    @Schema(description = "区")
    private String districtName;

    @Schema(description = "最后一次选中的校区")
    private String latestChoiceCampus;

    @Schema(description = "微信openid")
    private String openid;

}
