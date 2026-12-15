package com.yoao.plugin.customer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("crm_customer")
@EqualsAndHashCode(callSuper = true)
public class Customer extends BaseEntity {

    @TableField("name")
    private String name;

    @TableField("code")
    private String code;

    @TableField("phone")
    private String phone;

    @TableField("gender")
    private String gender;

    @TableField("contact_name")
    private String contactName;

    @TableField("contact_mobile")
    private String contactMobile;

    @TableField(value = "referee_customer_code")
    private String refereeCustomerCode;

    /** 认证时分享人客户编码(客户通过分享人进入小程序并完成手机号认证时记录) */
    @TableField(value = "auth_referee_customer_code")
    private String authRefereeCustomerCode;

    @TableField(value = "birthday")
    private LocalDate birthday;

    @TableField(value = "head_img")
    private String headImg;

    @TableField(value = "source_terminal")
    private String sourceTerminal;

    @TableField(value = "source_type")
    private String sourceType;

    /** 客户阶段: fans/clue/opportunity/deal/repurchase */
    @TableField(value = "stage")
    private String stage;

    /** 认证状态: unauthorized/authorized */
    @TableField(value = "auth_status")
    private String authStatus;

    /** 认证时间 */
    @TableField(value = "auth_time")
    private LocalDateTime authTime;

    /** 黑名单状态: normal/blacklist */
    @TableField(value = "blacklist_status")
    private String blacklistStatus;

    /** 拉黑原因 */
    @TableField(value = "blacklist_reason")
    private String blacklistReason;

    /** 拉黑时间 */
    @TableField(value = "blacklist_time")
    private LocalDateTime blacklistTime;

    /** 沉默标记: normal/silent */
    @TableField(value = "silent_status")
    private String silentStatus;

    /** 无效客户状态: normal/invalid(电话空号/多次拒绝/明确无需求) */
    @TableField(value = "invalid_status")
    private String invalidStatus;

    /** 无效原因 */
    @TableField(value = "invalid_reason")
    private String invalidReason;

    /** 回公海次数 */
    @TableField(value = "return_pool_count")
    private Integer returnPoolCount;

    /** 最后联系时间 */
    @TableField(value = "last_contact_time")
    private LocalDateTime lastContactTime;

    /** 注册渠道: natural/referral/employee */
    @TableField(value = "register_channel")
    private String registerChannel;

    /** 是否在公海池: yes/no */
    @TableField(value = "in_pool")
    private String inPool;

    /** 进入公海池时间 */
    @TableField(value = "pool_enter_time")
    private LocalDateTime poolEnterTime;

    /** 进入公海池原因 */
    @TableField(value = "pool_enter_reason")
    private String poolEnterReason;

    /** 首次成交时间 */
    @TableField(value = "first_deal_time")
    private LocalDateTime firstDealTime;

    /** 成交次数 */
    @TableField(value = "deal_count")
    private Integer dealCount;

    /** 微信昵称 */
    @TableField(value = "nickname")
    private String nickname;

    /** 客户标签(逗号分隔) */
    @TableField(value = "tags")
    private String tags;

    /** 身份等级 */
    @TableField(value = "identity_level")
    private String identityLevel;

    /** LTV等级 */
    @TableField(value = "ltv_level")
    private String ltvLevel;

    /** 累计消费金额 */
    @TableField(value = "total_spend_amount")
    private java.math.BigDecimal totalSpendAmount;

    /** 微信号 */
    @TableField(value = "wechat")
    private String wechat;

    /** QQ号 */
    @TableField(value = "qq")
    private String qq;

    /** 邮箱 */
    @TableField(value = "email")
    private String email;

    /** 证件号码 */
    @TableField(value = "id_number")
    private String idNumber;

    /** 备注 */
    @TableField(value = "remarks")
    private String remarks;

    /** 所属校区(校区编码，对应 sys_org.code) */
    @TableField(value = "belong_campus")
    private String belongCampus;

    /** 来源大类（流量入口）：poster、link、moment（朋友圈） */
    @TableField(value = "register_source_category")
    private String registerSourceCategory;

    /** 来源中类（内容形态）：product（商品）、card（名片）、courseware（课件）、audio（音频） */
    @TableField(value = "register_source_type")
    private String registerSourceType;

    /** 来源小类（具体ID）：课程code、课件code等 */
    @TableField(value = "register_source_detail")
    private String registerSourceDetail;

    /** 最近足迹时间（来自 t_footprints 子查询，非表字段） */
    @TableField(exist = false)
    private LocalDateTime lastFootprintTime;
}
