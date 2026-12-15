package com.yoao.plugin.hl.constant;

/**
 * <p>
 * 类目相关字典
 * </p>
 *
 * @author myk
 * @since 2020-11-25
 */
public class CategoryConstant {

    public CategoryConstant() {

    }
//--------------------------------------------- -- 展示和基础公共 ↓ ------------------------------------------------------

    /**
     * 类目级别,父code: 116061899456038888067377
     */
    public static final String CATEGORY_MODEL_TYPE = "116061899456038888067377";                      //父级
    public static final String CATEGORY_MODEL_TYPE_SYSTEM_LEVEL = "116061899641678888258683";               //系统级（不可删除）
    public static final String CATEGORY_MODEL_TYPE_APPLICATION_LEVEL = "116061899747228888217306";          //应用级
    public static final String CATEGORY_MODEL_TYPE_PRODUCT_LIBRARY_LEVEL = "1202105071516458888878802";     //产品库

    /**
     * 内容范围  父类：1202012081414008888841600
     */
    public static final String CATEGORY_TYPE = "1202012081414008888841600";                                     //父节点
    public static final String CATEGORY_TYPE_OFFLINE_COURSES = "15973720243920011872835";                     //线下课程
    public static final String CATEGORY_TYPE_ONLINE_COURSES = "116000632470668888732883";                     //线上课程
    public static final String CATEGORY_TYPE_PHYSICAL_GOODS = "1202012081414238888852262";                    //实体商品
    public static final String CATEGORY_TYPE_ENTERPRISE_SERVICES = "1202012081415308888609381";               //企业服务
    public static final String CATEGORY_TYPE_GOODS_BRAND = "1202104221038048888639886";                       //商品品牌
//-------------------------------------------------- 基础类目 ↓ ---------------------------------------------------------

    /**
     * 最大类目层级
     */
    public static final Integer CATEGORY_MAX_LEVEL = 4;

    /**
     * 资质  父类：116270118180148888007538
     */
    public static final String MERCHANT_CATEGORY_QUALIFICATION = "116270118180148888007538";               //父节点



//-------------------------------------------------- 展示类目 ↓ ---------------------------------------------------------


    /**
     * 展示类目配置关联方式  父类：1202012071723358888876722
     */
    public static final String JOIN_CONDITION = "1202012071723358888876722";         //父节点
    public static final String JOIN_CONDITION_SINGLE_ASSOCIATION = "1202012071723588888930239";         //单处关联
    public static final String JOIN_CONDITION_MULTIPLE_ASSOCIATION = "1202012071724148888455244";       //多处关联


    /**
     * 字典关联类型  父类：1202012081515298888287118
     */
    public static final String JOIN_TYPE = "1202012081515298888287118";                     //父节点
    public static final String JOIN_TYPE_CONTENT = "1202012081515458888129526";             //内容
    public static final String JOIN_TYPE_CATEGORY = "1202012081515518888501710";            //类目


    /**
     * t_category_display_entity.entity_type    这个字段如果是 类目 则值是这个  如果是实体 则是 CATEGORY_TYPE
     * 展示类目关联类目类型  父类：1202012111005038888092276
     */
    public static final String ENTITY_TYPE = "1202012111005038888092276";                                //父节点
    public static final String ENTITY_TYPE_BASIC_CATEGORY = "1202012111005158888858252";                 //基础类目
    public static final String ENTITY_TYPE_DISPLAY_CATEGORY = "1202012111005248888901021";               //展示类目


    /**
     * 同步状态  父类：1202104021626488888859108
     */
    public static final String SYNC_PRODUCT_STATUS = "1202104021626488888859108";               //父节点
    public static final String SYNC_PRODUCT_STATUS_WAIT = "1202104021627168888921710";          //待同步
    public static final String SYNC_PRODUCT_STATUS_SUCCESS = "1202104021627228888482702";       //已同步
    public static final String SYNC_PRODUCT_STATUS_FAIL = "1202104021627298888248540";          //同步失败


    /**
     * 展示类目类目类型  父类：116339500412728888260099
     */
    public static final String CATEGORY_BIZ_TYPE = "116339500412728888260099";                     //父节点
    public static final String CATEGORY_BIZ_TYPE_ROUTINE = "116339501462438888805606";             //常规类型
    public static final String CATEGORY_BIZ_TYPE_DISTRIBUTION = "116339501552258888909835";        //分销类型
    public static final String CATEGORY_BIZ_TYPE_CHOICE = "116339501610308888723473";              //严选类型
    public static final String CATEGORY_BIZ_TYPE_INTEGRAL = "116339501700278888751334";            //积分商品
    public static final String CATEGORY_BIZ_TYPE_BRAND = "116345254491348888036407";               //品牌
    public static final String CATEGORY_BIZ_TYPE_VIP = "116348176992508888036362";                 //会员
    public static final String CATEGORY_BIZ_TYPE_BOUTIQUE_VIP = "117228476179158888225201";        //精品订单类型


}
