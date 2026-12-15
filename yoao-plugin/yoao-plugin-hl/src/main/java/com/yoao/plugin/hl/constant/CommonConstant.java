package com.yoao.plugin.hl.constant;


public class CommonConstant {
    private CommonConstant() {
    }

    public static final String YES_NO = "yes_no";//是否父类型
    public static final String YES = "yes_no_yes";//是
    public static final String NO = "yes_no_no";//否

    public static final String COMMON_STATUS = "common_status";
    public static final String COMMON_STATUS_ENABLED = "common_status_enabled";//启用
    public static final String COMMON_STATUS_DISABLED = "common_status_disabled";//停用

    /**
     * 分享海报类型
     */
    public static final String SHARE_POSTER_TYPE = "17845081882160001833693";
    public static final String SHARE_POSTER_TYPE_EXAM_PAPER = "17929801935850001696984";//试卷
    public static final String SHARE_POSTER_TYPE_QUESTIONNAIRE = "17929802145660001618812";//问卷
    public static final String SHARE_POSTER_TYPE_COLUMN = "17929802404110001796898";//专栏




    /**
     * 广告页状态
     */
    public static final String ADVERTISING_STATUS = "17845406705930001615359";
    public static final String ADVERTISING_STATUS_DRAFT = "17845406899270001784073";//草稿
    public static final String ADVERTISING_STATUS_ONLINE = "17845406976900001528678";//上架
    public static final String ADVERTISING_STATUS_OFFLINE = "17845407032570001513718";//下架

    /**
     * 广告页位置
     */
    public static final String ADVERTISING_LOCATION = "17845457549810001669866";
    public static final String ADVERTISING_LOCATION_HOME = "17845457672090001166229";//首页广告


    /**
     * 朗读音视频类型
     */
    public static final String READ_AUDIO_VIDEO_TYPE = "17846007431740001359395";
    public static final String READ_AUDIO_VIDEO_TYPE_AUDIO = "17846007548260001499880";//音频
    public static final String READ_AUDIO_VIDEO_TYPE_VIDEO = "17846007617100001932875";//视频


    /**
     * 朗读音频审核状态；待审核，审核通过，审核不通过
     */
    public static final String READ_AUDIO_AUDIT_STATUS = "17881542960310001469758";
    public static final String READ_AUDIO_AUDIT_STATUS_WAIT = "17881543051030001592505";//待审核
    public static final String READ_AUDIO_AUDIT_STATUS_PASS = "17881543829310001887346";//审核通过
    public static final String READ_AUDIO_AUDIT_STATUS_REJECT = "17881544061930001982139";//审核不通过

    /**
     * 音频解析类型
     */
    public static final String DICT_AUDIO_ANALYSIS_TYPE = "17884840279200001706808";
    public static final String DICT_AUDIO_ANALYSIS_TYPE_TEXT_RECOGNITION = "17884840378510001217004";//文本识别
    public static final String DICT_AUDIO_ANALYSIS_TYPE_SPEECH_RECOGNITION = "17884840407840001000030";//敏感词检测

    /**
     * 稿件默认背景图
     */
    public static final String DEFAULT_BACKGROUND_IMAGE = "17888456491360001046619";

    /**
     * 订单交易单实际支付状态 父
     */
    public static final String DICT_ORDER_TRADE_REAL_PAY_STATUS_BE_PAID = "1202103181400528888627492";//待支付
    public static final String DICT_ORDER_TRADE_REAL_PAY_STATUS_PART = "1202103181400578888353355";//部分支付
    public static final String DICT_ORDER_TRADE_REAL_PAY_STATUS_PAY_FINISH = "1202103181400578888353355";//支付完成

    public static final String DICT_ORDER_TRADE_DTL_UNPAY = "1202012151425498888628190";//待支付
    public static final String DICT_ORDER_TRADE_DTL_SUCCESS = "1202012151425548888041646";//支付成功
    public static final String DICT_ORDER_TRADE_DTL_FAIL = "116361687783508888869457";//已作废（已取消）

    public static final String ORDER_PAY_POLL_KEY = "orderTradeDtlPoll:%s";

    public static final String ORDER_PAY_POLL_EXT_KEY = "orderTradeDtlExtPoll:%s";

    public static final String ORDER_PAY_LOCK_KEY = "orderPayLock:%s";

    public static final String PAY_NOTIFY_EXCEPTION_MESSAGE = "开始时间:%s,异常时间:%s,执行异常:%s";


    /**
     * 订单交易异常状态 父：1202103181407378888112328
     */
    public static final String DICT_ORDER_TRADE_FAIL_STATUS = "1202103181407378888112328";//父
    public static final String DICT_ORDER_TRADE_FAIL_STATUS_NORMAL = "1202103181407488888819110";//正常
    public static final String DICT_ORDER_TRADE_FAIL_STATUS_ABNORMAL = "1202103181407548888786012";//异常

    public static final String DICT_ORDER_STATUS = "116062919671198888639960"; //订单状态父code
    public static final String DICT_ORDER_STATUS_TO_PAID = "1202011271718478888579391";//订单待支付
    public static final String DICT_ORDER_STATUS_CANCEL = "1202011271718568888010433";//订单已取消
    public static final String DICT_ORDER_STATUS_PAID_ALL = "1202011271719228888313417";//订单已支付
    public static final String DICT_ORDER_STATUS_CLOSED = "1202011271719298888433205";//订单已关闭

    public static final String DICT_ONLINE_STUDY_TYPE = "116000632470668888732883";//课程父code
    public static final String DICT_ONLINE_STUDY_TYPE_VIDEO = "116000632946488888137265";    //音视频单课
    public static final String DICT_ONLINE_STUDY_TYPE_ARTICLE = "116000633033378888460467";    //图文
    public static final String DICT_ONLINE_STUDY_TYPE_COLUMN = "116000633116488888310379";    //专栏

    /**
     * 字典课程状态:15973724500420011167510
     */
    public static final String DICT_COURSE_STATUS = "15973724500420011167510";//父code
    public static final String DICT_COURSE_STATUS_DRAFT = "15973725291430011977912";//草稿
    public static final String DICT_COURSE_STATUS_ON_SHELF = "15973725579180011047799";//上架
    public static final String DICT_COURSE_STATUS_OFF_SHELF = "15973725862620011529122";//下架

    public static final Integer CATEGORY_MAX_LEVEL = 4;

    /**
     * 字典上架设置；父：116003127956858888155194
     */
    public static final String DICT_ONLINE_SET_TYPE = "116003127956858888155194"; // 父
    public static final String DICT_ONLINE_SET_TYPE_SETTING_NOW = "116003128066618888456738"; // 立即上架
    public static final String DICT_ONLINE_SET_TYPE_SETTING_SCHEDULED = "116003128111708888308904"; // 定时上架
    public static final String DICT_ONLINE_SET_TYPE_SETTING_DRAFT = "116003128178398888417662"; // 暂不上架

    /**
     * 音视频资源存储类型
     */
    public static final String DICT_RESOURCE_STORE_TYPE = "116280460480848888157423"; //父code
    public static final String DICT_RESOURCE_STORE_TYPE_LINK = "116280460792748888700683"; //链接
    public static final String DICT_RESOURCE_STORE_TYPE_VIDEO = "116280460916818888144237"; //videoId

    /**
     * 课程图片资源类型
     */
    public static final String COURSE_MATERIAL_PICTURE_TYPE_MASTER = "15973698992050011511825";//主图
    public static final String COURSE_MATERIAL_PICTURE_TYPE_SLIDESHOW = "15973699363830011090290";//轮播图
    public static final String COURSE_MATERIAL_PICTURE_TYPE_PLAYER = "15973699164890011099918";//播放器贴片

    public static final String DICT_STATUS = "15979143219768888991694";//父
    public static final String DICT_STATUS_ENABLE = "15979143454188888861784";//启用
    public static final String DICT_STATUS_UNABLE = "15979143542958888587997";//停用

    public static final String TREE_IS_LEAF_YES = "1";//是
    public static final String TREE_IS_LEAF_NO = "0";//否

    public static final String DICT_BUSINESS_PRODUCT_ONLINE_STUDY = "116000632470668888732883"; //线上课程


    public static final String DICT_PAYMENT_VOUCHER_PAYTYPE = "1202103301052508888698451"; //父code
    public static final String DICT_PAYMENT_VOUCHER_PAYTYPE_PERSON = "1202103301053288888783122"; //个人
    public static final String DICT_PAYMENT_VOUCHER_PAYTYPE_ENTERPRISE = "1202103301053358888400134"; //企业

    public static final String DICT_TRADE_TYPE_ONLINE_STUDY_BUY= "116062914002598888251800";//线上课程订单
    public static final String DICT_ORDER_TRADE_STATUS_BE_PAID = "1202103181400528888627492";//待支付
    public static final String DICT_ORDER_TRADE_STATUS_PAY_FINISH = "1202103181401038888169004";//支付完成
    public static final String DICT_ORDER_TRADE_STATUS_FAIL = "116378908407248888403082";//已取消(关闭)


    public static final String DICT_CUSTOMER_ONLINE_STUDY = "1202012231532078888398388";//父
    public static final String DICT_CUSTOMER_ONLINE_STUDY_ACTIVATED = "1202012231534568888837555";//激活
    public static final String DICT_CUSTOMER_ONLINE_STUDY_ACTIVATED_EXPIRED = "1202012231535028888806767";//过期
    public static final String DICT_CUSTOMER_ONLINE_STUDY_CLOSED = "116856841666338888387487";//已取消


    public static final String DICT_CUSTOMER_ONLINE_STUDY_EQUITY_SOURCE="1202012231541328888756524";//父
    public static final String DICT_CUSTOMER_ONLINE_STUDY_EQUITY_SOURCE_BUY = "1202012231541568888706405";//新购
    public static final String DICT_CUSTOMER_ONLINE_STUDY_EQUITY_SOURCE_MANUAL = "117917932219668888181992";//手动处理

    /**
     * 线上课程权限手动操作类型
     */
    public static final String DICT_MANUAL_OPERATION_TYPE = "17917927141650001167041";//父
    public static final String DICT_MANUAL_OPERATION_TYPE_OPEN = "17917927271690001287156";//开通权限
    public static final String DICT_MANUAL_OPERATION_TYPE_CLOSE = "17917927356680001917565";//关闭权限

    /**
     * 音视频类型
     */
    public static final String DICT_ONLINE_STUDY_MEDIA_TYPE="1202101271703258888390276";//父code
    public static final String DICT_ONLINE_STUDY_MEDIA_TYPE_AUDIO="1202101271703358888780519";//音频
    public static final String DICT_ONLINE_STUDY_MEDIA_TYPE_VIDEO="1202101271703408888523469";//视频

    /**
     * 讲师状态
     */
    public static final String DICT_LECTURER_STATUS = "17919686948330001933593";//父code
    public static final String DICT_LECTURER_STATUS_COOPERATING = "17919687162970001712991"; //合作中
    public static final String DICT_LECTURER_STATUS_FREEZING = "17919687267630001777626";//冻结中

    /**
     * 性别
     */
    public static final String DICT_SEX = "customer_gender";//父code
    //男
    public static final String DICT_SEX_MALE = "customer_gender_male";
    //女
    public static final String DICT_SEX_FEMALE = "customer_gender_female";

    public static final String DICT_TRADE_SOURCE_TYPE_DEFAULT = "17841658264750001769104";//小程序下单

    public static final String DICT_VIRTUAL_PAYMENT_CALLBACK_EVENT = "17939550402660001641396";//虚拟支付回调

}
