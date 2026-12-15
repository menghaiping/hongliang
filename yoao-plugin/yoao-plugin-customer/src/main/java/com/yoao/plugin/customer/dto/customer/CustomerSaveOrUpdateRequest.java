package com.yoao.plugin.customer.dto.customer;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户保存请求")
public class CustomerSaveOrUpdateRequest extends BaseRequest {

    @IdValue
    @Schema(description = "客户ID", example = "1")
    private Long id;

    @NotBlank
    @Schema(description = "姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    @Size(max = 20, message = "长度不能超过20个字符")
    private String name;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号，只能为数字")
    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "性别字典值", example = "male")
    private String gender;

    @Schema(description = "国家", example = "中国")
    private String country;

    @Schema(description = "省", example = "广东省")
    private String province;

    @Schema(description = "市", example = "深圳市")
    private String city;

    @Schema(description = "区", example = "南山区")
    private String district;

    @Schema(description = "详细地址", example = "科技园北区")
    @Size(max = 100, message = "长度不能超过100个字符")
    private String detailAddress;

    @Schema(description = "头像", example = "https://www.baidu.com/img/bd_logo1.png")
    private String headImg;

    @Schema(description = "紧急联系人", example = "张三")
    @Size(max = 20, message = "长度不能超过20个字符")
    private String contactName;

    @Schema(description = "紧急联系人电话", example = "13800138000")
    private String contactMobile;

    @Schema(description = "推荐人customerCode", example = "1234567890")
    private String refereeCustomerCode;

    @Schema(description = "生日", example = "2000-01-01")
    private LocalDate birthday;

    @Schema(description = "来源类型", example = "1234567890")
    private String sourceType;

    @Schema(description = "昵称", example = "小明")
    @Size(max = 128, message = "昵称长度不能超过128个字符")
    private String nickname;

    @Schema(description = "微信号", example = "wx123456")
    @Size(max = 64, message = "微信号长度不能超过64个字符")
    private String wechat;

    @Schema(description = "QQ号", example = "123456")
    @Size(max = 32, message = "QQ号长度不能超过32个字符")
    private String qq;

    @Schema(description = "邮箱", example = "test@example.com")
    @Size(max = 128, message = "邮箱长度不能超过128个字符")
    private String email;

    @Schema(description = "证件号码", example = "320102199001011234")
    @Size(max = 64, message = "证件号码长度不能超过64个字符")
    private String idNumber;

    @Schema(description = "备注", example = "重要客户")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remarks;

    @Schema(description = "所属校区(机构编码)", example = "ORG001")
    private String orgCode;

}
