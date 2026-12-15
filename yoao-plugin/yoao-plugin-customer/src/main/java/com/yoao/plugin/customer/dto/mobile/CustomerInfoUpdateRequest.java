package com.yoao.plugin.customer.dto.mobile;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "移动端客户信息更新请求")
public class CustomerInfoUpdateRequest extends BaseRequest {

    @Schema(description = "头像", example = "https://www.baidu.com/img/bd_logo1.png")
    private String headImg;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "性别字典值", example = "male")
    private String gender;

    @Schema(description = "生日", example = "2000-01-01")
    private LocalDate birthday;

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
}
