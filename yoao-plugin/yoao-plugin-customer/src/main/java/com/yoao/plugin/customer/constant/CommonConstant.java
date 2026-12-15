package com.yoao.plugin.customer.constant;


public class CommonConstant {
    private CommonConstant() {
    }

    // ==================== 锁定状态 ====================
    public static final String CUSTOMER_BELONG_LOCK_STATUS = "17841132386790001267045";
    public static final String CUSTOMER_BELONG_LOCK_STATUS_UNLOCK = "17841132561120001382488";//未锁定
    public static final String CUSTOMER_BELONG_LOCK_STATUS_TEMPORARY_LOCK = "17841133351870001590589";//临时锁定
    public static final String CUSTOMER_BELONG_LOCK_STATUS_PERMANENT_LOCK = "17841133252970001694049";//永久锁定

    // ==================== 来源类型 ====================
    public static final String CUSTOMER_SOURCE_TYPE = "17841144551010001513179";
    public static final String CUSTOMER_SOURCE_TYPE_BACKEND_ENTRY = "17841144805310001093359";//后台录入
    public static final String CUSTOMER_SOURCE_TYPE_MINI_PROGRAM = "17841145246550001110563";//小程序注册

    // ==================== 归属类型 ====================
    public static final String CUSTOMER_BELONG_EMPLOYEE_TYPE = "17841173602820001895056";
    /**
     * @deprecated 数据字典值不应再作为 belong_employee_type 使用。
     * 应使用归属线配置的 roleCode（如 default_level_1），通过
     * {@code CustomerBelongDomainService.resolveDefaultRoleCode()} 获取。
     */
    @Deprecated
    public static final String CUSTOMER_BELONG_EMPLOYEE_TYPE_CUSTOMER_BELONG = "17841173793620001639063";

    // ==================== 通用状态 ====================
    public static final String COMMON_STATUS = "common_status";
    public static final String COMMON_STATUS_ENABLED = "common_status_enabled";//启用
    public static final String COMMON_STATUS_DISABLED = "common_status_disabled";//停用

    // ==================== 客户阶段 ====================
    public static final String CUSTOMER_STAGE_FANS = "customer_stage_fans";               //粉丝(已注册未认证)
    public static final String CUSTOMER_STAGE_CLUE = "customer_stage_clue";               //线索客户(已认证,无咨询/加购)
    public static final String CUSTOMER_STAGE_OPPORTUNITY = "customer_stage_opportunity"; //商机客户(有咨询/加购/待支付)
    public static final String CUSTOMER_STAGE_DEAL = "customer_stage_deal";               //成交客户(首单支付成功)
    public static final String CUSTOMER_STAGE_REPURCHASE = "customer_stage_repurchase";   //复购客户(二次及以上购买)

    // ==================== 认证状态 ====================
    public static final String CUSTOMER_AUTH_UNAUTHORIZED = "customer_auth_unauthorized"; //未认证
    public static final String CUSTOMER_AUTH_AUTHORIZED = "customer_auth_authorized";     //已认证

    // ==================== 黑名单状态 ====================
    public static final String BLACKLIST_STATUS_NORMAL = "normal";     //正常
    public static final String BLACKLIST_STATUS_BLACKLIST = "blacklist"; //黑名单

    // ==================== 沉默状态 ====================
    public static final String SILENT_STATUS_NORMAL = "normal"; //正常
    public static final String SILENT_STATUS_SILENT = "silent"; //沉默

    // ==================== 无效客户状态 ====================
    public static final String INVALID_STATUS_NORMAL = "normal";   //正常
    public static final String INVALID_STATUS_INVALID = "invalid"; //无效(电话空号/多次拒绝/明确无需求)

    // ==================== 公海池状态 ====================
    public static final String POOL_STATUS_YES = "yes"; //在公海池
    public static final String POOL_STATUS_NO = "no";   //不在公海池

    // ==================== 注册渠道 ====================
    public static final String REGISTER_CHANNEL_NATURAL = "natural";   //自然流量
    public static final String REGISTER_CHANNEL_REFERRAL = "referral"; //转介绍
    public static final String REGISTER_CHANNEL_EMPLOYEE = "employee"; //业务员拓展

    // ==================== 公海池操作类型 ====================
    public static final String POOL_ACTION_ENTER = "enter_pool"; //进入公海
    public static final String POOL_ACTION_CLAIM = "claim";      //领取
    public static final String POOL_ACTION_ASSIGN = "assign";    //分配
    public static final String POOL_ACTION_RELEASE = "release";  //释放

    // ==================== 阶段触发方式 ====================
    public static final String STAGE_TRIGGER_AUTO = "auto";     //自动
    public static final String STAGE_TRIGGER_MANUAL = "manual"; //手动

    // ==================== YES/NO ====================
    public static final String YES = "yes";
    public static final String NO = "no";

    // ==================== 标签系统类型 ====================
    public static final String TAG_SYS_TYPE_SYSTEM = "17865014105800001810849";//系统标签
    public static final String TAG_SYS_TYPE_CUSTOM = "17865014195400001645912";//自定义标签
}
