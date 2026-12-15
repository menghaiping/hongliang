package com.yoao.plugin.customer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客户公司信息表
 */
@Data
@TableName("crm_customer_company")
@EqualsAndHashCode(callSuper = true)
public class CustomerCompany extends BaseEntity {

    /** 客户编码 */
    @TableField("customer_code")
    private String customerCode;

    /** 公司名称 */
    @TableField("company_name")
    private String companyName;

    /** 所属行业 */
    @TableField("industry")
    private String industry;

    /** 公司规模 */
    @TableField("company_size")
    private String companySize;

    /** 公司年收入 */
    @TableField("annual_revenue")
    private String annualRevenue;

    /** 公司职位 */
    @TableField("job_title")
    private String jobTitle;

    /** 公司地址 */
    @TableField("company_address")
    private String companyAddress;

    /** 行业标杆 */
    @TableField("industry_benchmark")
    private String industryBenchmark;

}
