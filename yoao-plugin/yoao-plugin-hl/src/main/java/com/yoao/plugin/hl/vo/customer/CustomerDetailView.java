package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "客户详情视图")
public class CustomerDetailView {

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

    @Schema(description = "微信昵称", example = "小马宝莉")
    private String wechatNickname;

    @Schema(description = "居住地址", example = "江苏省苏州市工业园区金鸡湖大道88号")
    private String address;

    @Schema(description = "国家")
    private String country;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "区")
    private String district;

    @Schema(description = "紧急联系人", example = "李华")
    private String contactName;

    @Schema(description = "紧急联系号码", example = "13912345678")
    private String contactMobile;

    @Schema(description = "推荐人customerCode", example = "S0000001")
    private String refereeCustomerCode;

    @Schema(description = "推荐人姓名", example = "李老师")
    private String refereeName;

    @Schema(description = "推荐人电话", example = "15900159000")
    private String refereePhone;

    @Schema(description = "来源类型", example = "312312312312")
    private String sourceType;

    @Schema(description = "来源类型名称", example = "后台录入")
    private String sourceTypeName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "详细地址", example = "科技园北区")
    private String detailAddress;

    @Schema(description = "所属校区")
    private String belongCampus;

    @Schema(description = "总课时数")
    private Long totalClassNum;

    @Schema(description = "剩余课时数")
    private Long remainingClassNum;

    @Schema(description = "是否在读")
    private String isStudying;

    @Schema(description = "是否在读名称")
    private String isStudyingName;

    @Schema(description = "在读阶段")
    private String studyPeriod;

    @Schema(description = "客户归属", example = "[]")
    private List<CustomerBelongView> customerBelongViewList;

    @Schema(description = "客户标签", example = "[]")
    private List<CustomerTagView> customerTagViewList;

    @Schema(description = "客户分类", example = "[]")
    private List<CustomerCategoryView> customerCategoryViewList;


}
