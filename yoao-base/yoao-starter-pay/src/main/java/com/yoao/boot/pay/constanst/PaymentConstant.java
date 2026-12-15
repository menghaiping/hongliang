package com.yoao.boot.pay.constanst;

import com.google.common.collect.Sets;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class PaymentConstant {


    /**
     * JSON 应格式
     */
    public static final String FORMAT_JSON = "json";
    /**
     * XML 应格式
     */
    public static final String FORMAT_XML = "xml";

    /**
     * 统一下单接口URL
     */
    public static final String WX_ORDER_UNIFIED_URL = "https://api.mch.weixin.qq.com/pay/unifiedorder";
    /**
     * 查询订单单接口URL
     */
    public static final String WX_ORDER_QUERY_URL = "https://api.mch.weixin.qq.com/pay/orderquery";
    /**
     * 关闭订单接口URL
     */
    public static final String WX_ORDER_CLOSE_URL = "https://api.mch.weixin.qq.com/pay/closeorder";
    /**
     * 退货订单接口URL
     */
    public static final String WX_ORDER_REFUND_URL = "https://api.mch.weixin.qq.com/secapi/pay/refund";
    /**
     * 商户支付
     */
    public static final String TRANSFERS_URL = "https://api.mch.weixin.qq.com/mmpaymkttransfers/promotion/transfers";


    /**
     * 微信分账地址
     */
    public static final String WX_MERCHANTS_SETTLE_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/orders";
    /**
     * 微信分账查询结果地址
     */
    public static final String WX_MERCHANTS_SETTLE_QUERY_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/orders";
    /**
     * 微信分账回退地址
     */
    public static final String WX_MERCHANTS_SETTLE_RETURN_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/returnorders";
    /**
     * 微信查询分账退回结果地址
     */
    public static final String WX_MERCHANTS_SETTLE_RETURN_QUERY_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/returnorders";
    /**
     * 微信结算地址
     */
    public static final String WX_MERCHANTS_FINISH_SETTLE_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/finish-order";
    /**
     * 微信退款地址
     */
    public static final String WX_MERCHANTS_REFUND_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/refunds/apply";
    /**
     * 微信查询退款结果地址
     */
    public static final String WX_MERCHANTS_REFUND_QUERY_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/refunds/id/";
    /**
     * 微信查询账户余额地址
     */
    public static final String WX_MERCHANTS_BALANCE_QUERY_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/fund/balance/";
    /**
     * 微信余额提现地址
     */
    public static final String WX_MERCHANTS_WITHDRAW_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/fund/withdraw";
    /**
     * 微信查询余额提现结果地址
     */
    public static final String WX_MERCHANTS_WITHDRAW_QUERY_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/fund/withdraw/";
    /**
     * 微信提现账号信息地址
     */
    public static final String WX_MERCHANTS_QUERY_SUB_URL = "https://api.mch.weixin.qq.com/v3/apply4sub/sub_merchants/";
    /**
     * 微信查询分账账单地址
     *
     * @author YHB
     * @date 2021/11/30 13:55
     * @return
     **/
    public static final String WX_MERCHANTS_PROFIT_SHARING_BILLS_URL = "https://api.mch.weixin.qq.com/v3/profitsharing/bills";
    /**
     * 微信查询账单地址
     *
     * @author YHB
     * @date 2021/11/30 13:55
     * @return
     **/
    public static final String WX_MERCHANTS_BILLS_URL = "https://api.mch.weixin.qq.com/v3/bill/tradebill";
    /**
     * 每日余额
     *
     * @author YHB
     * @date 2021/11/30 16:15
     * @return
     **/
    public static final String WX_MERCHANTS_END_DAY_BALANCE_URL = "https://api.mch.weixin.qq.com/v3/ecommerce/fund/enddaybalance/";
    /**
     * 添加分账结算方
     *
     * @Author YHB
     * @Date 2022/4/8 10:18
     **/
    public static final String WX_MERCHANTS_RECEIVERS_ADD = "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/receivers/add";
    /**
     * 查询是否已经支付
     *
     * @Author YHB
     * @Date 2022/4/8 10:18
     **/
    public static final String WX_MERCHANTS_QUERY_PAY_RESULT = "https://api.mch.weixin.qq.com/v3/combine-transactions/out-trade-no/";


    //小程序支付回调
    public static final String TRADE_SERVICE_TYPE_MINIP = "minip";
    public static final String TRADE_SERVICE_TYPE_APPLEPAY = "applepay";
    //支付结果
    public static final String STATUS_PAY_SUCCESS = "SUCCESS";
    public static final String STATUS_PAY_FAIL = "FAIL";

    //退款结果
    /**
     * 退款成功
     */
    public static final String STATUS_REFUND_SUCCESS = "SUCCESS";
    /**
     * 执行中
     */
    public static final String STATUS_REFUND_PROCESSING = "PROCESSING";
    /**
     * 退款失败
     */
    public static final String STATUS_REFUND_FAIL = "FAIL";

    public static final String STATUS_PAY_SEND_MQ = "mq";

    public static final Integer TRADE_TYPE_REFUND = 2;
    public static final Integer TRADE_TYPE_PAY = 1;

    /**
     * 支付或退款日志状态-后期考虑换成字典
     * */
    /**
     * 支付或退款日志状态-初始化
     */
    public static final String LOG_STATUS_INIT = "0";
    /**
     * 支付或退款日志状态-支付/退款成功
     */
    public static final String LOG_STATUS_SUCCESS = "1";
    /**
     * 支付或退款日志状态-支付/退款失败
     */
    public static final String LOG_STATUS_FAILURE = "2";
    /**
     * 支付或退款日志状态-关闭
     */
    public static final String LOG_STATUS_CLOSED = "3";
    /**
     * 支付或退款日志状态-执行中:比如第三方正在退款中
     */
    public static final String LOG_STATUS_PROCESSING = "4";


    public static final String REDIS_KEY_PRE_PAYMENT = "order:pre:payment:{0}";
    public static final String REDIS_KEY_PAYMENT_CONFIG = "payment:config:{0}:{1}";

    /**
     * 执行成功
     */
    public static final Integer PROCESS_SUCCESS = 0;

    /**
     * ios服务器端校验时状态
     */
    public static final Integer IOS_PAY_SUCCESS = 0;
    /**
     * ios支付生产环境
     **/
    public static final String IOS_PAY_ENVIRONMENT_PRODUCTION = "Production";
    /**
     * ios支付沙箱环境
     **/
    public static final String IOS_PAY_ENVIRONMENT_SANDBOX = "Sandbox";


    /**
     * 微信支付服务终端方式
     */
    public static final String WX_SERVICE_TYPE_APP = "APP";
    public static final String WX_SERVICE_TYPE_JSAPI = "JSAPI";
    public static final String WX_SERVICE_TYPE_NATIVE = "NATIVE";
    public static final String WX_SERVICE_TYPE_H5 = "H5";
    public static final String WX_SERVICE_TYPE_MINI_PROGRAM = "MINI_PROGRAM";
    public static final String WX_SERVICE_TYPE_MWEB = "MWEB";


    public static final String TRADE_SERVICE_TYPE_ALIPAY_APP = "1202012311531518888319097";

    public static final String TRADE_SERVICE_TYPE_ALIPAY_MINI = "117182659790218888554602";

    public static final String TRADE_SERVICE_TYPE_ALIPAY_WEB = "117471914400508888366645";

    public static final String TRADE_SERVICE_TYPE_ALIPAY_QR_CODE = "117674941490358888522459";

    public static final String MP_ALI_TO_ALI = "mp_ali_to_ali";

    public static final String TRADE_SERVICE_TYPE_WXPAY_APP = "1202012311531378888675493";
    /**
     * 微信公众号
     */
    public static final String TRADE_SERVICE_TYPE_WXPAY_JSAPI = "1202012311532038888089709";
    /**
     * 微信小程序
     */
    public static final String TRADE_SERVICE_TYPE_WXPAY_MINI = "1202012311532198888899693";

    public static final String TRADE_SERVICE_TYPE_APPLE_APP = "116341962101018888273273";

    public static final String TRADE_SERVICE_TYPE_WXPAY_H5 = "1202101141437278888733300";

    public static final String TRADE_SERVICE_TYPE_WXPAY_MWEB = "117471839261998888939468";

    public static final String TRADE_SERVICE_TYPE_WXPAY_NATIVE = "117671730030628888219416";
    /**
     * 抖音支付
     */
    public static final String TRADE_SERVICE_TYPE_DOUYIN = "117142683539128888113472";
    /**
     * paypal支付
     */
    public static final String TRADE_SERVICE_TYPE_PAYPAL = "117154194496618888149688";

    public static final String TRADE_SERVICE_TYPE_GKASHPAY = "117285277439368888102560";

    /**
     * 分账支付-支付宝
     *
     * @author YHB
     * @date 2021/8/25 15:48
     * @return
     **/
    public static final String TRADE_SERVICE_TYPE_ALIPAY_APP_MERCHANTS = "116341965066308888381210";
    /**
     * 分账支付-微信app
     *
     * @author YHB
     * @date 2021/8/25 15:47
     * @return
     **/
    public static final String TRADE_SERVICE_TYPE_WXPAY_APP_MERCHANTS = "116341966103908888171938";
    /**
     * 分账支付-微信公众号
     */
    public static final String TRADE_SERVICE_TYPE_WXPAY_JSAPI_MERCHANTS = "116341965200638888281609";
    /**
     * 分账支付-小程序
     */
    public static final String TRADE_SERVICE_TYPE_WXPAY_MINI_MERCHANTS = "116341966277808888720017";
    /**
     * ICBC微信小程序
     */
    public static final String TRADE_SERVICE_TYPE_ICBC_MERCHANTS = "116458440481118888991228";


    /**
     * 微信视频号自定义支付
     */
    public static final String TRADE_SERVICE_TYPE_WX_VIDEO = "116662593996238888056604";

    /**
     * 微信小程序虚拟支付(道具/代币)
     * TODO 需在支付字典及t_payment_config中注册后替换为真实code
     */
    public static final String TRADE_SERVICE_TYPE_WXPAY_VIRTUAL = "117882282451418888210987";

    /**
     * 虚拟支付-查询现金订单(道具直购单)
     */
    public static final String VP_QUERY_ORDER_URL = "https://api.weixin.qq.com/xpay/query_order";
    /**
     * 虚拟支付-启动退款任务(退款为异步任务,结果需通过query_order查询)
     */
    public static final String VP_REFUND_ORDER_URL = "https://api.weixin.qq.com/xpay/refund_order";
    /**
     * 虚拟支付-启动批量上传道具任务(一次仅支持上传一个道具)
     */
    public static final String VP_START_UPLOAD_GOODS_URL = "https://api.weixin.qq.com/xpay/start_upload_goods";
    /**
     * 虚拟支付-查询批量上传道具任务
     */
    public static final String VP_QUERY_UPLOAD_GOODS_URL = "https://api.weixin.qq.com/xpay/query_upload_goods";
    /**
     * 虚拟支付-启动批量发布道具任务(一次仅支持发布一个道具)
     */
    public static final String VP_START_PUBLISH_GOODS_URL = "https://api.weixin.qq.com/xpay/start_publish_goods";
    /**
     * 虚拟支付-查询批量发布道具任务
     */
    public static final String VP_QUERY_PUBLISH_GOODS_URL = "https://api.weixin.qq.com/xpay/query_publish_goods";
    /**
     * 虚拟支付-通知已发货完成(仅现金单,正常通过xpay_goods_deliver_notify推送,
     * 仅异常推送失败时手动调用将单改成已发货)
     */
    public static final String VP_NOTIFY_PROVIDE_GOODS_URL = "https://api.weixin.qq.com/xpay/notify_provide_goods";
    /**
     * 虚拟支付-订单已发货状态(order.status=4)
     */
    public static final Integer VP_ORDER_STATUS_DELIVERED = 4;
    /**
     * 虚拟支付-订单发货中状态(order.status=3)
     */
    public static final Integer VP_ORDER_STATUS_DELIVERING = 3;

    public static final Integer VP_ORDER_STATUS_NOT_DELIVERED = 2;
    /**
     * 虚拟支付-道具发货通知事件
     */
    public static final String VP_EVENT_GOODS_DELIVER_NOTIFY = "xpay_goods_deliver_notify";
    /**
     * 虚拟支付-道具直购模式
     */
    public static final String VP_MODE_GOODS = "short_series_goods";
    /**
     * 虚拟支付-代币充值模式
     */
    public static final String VP_MODE_COIN = "short_series_coin";
    /**
     * 虚拟支付-前端拉起支付签名uri(固定值)
     */
    public static final String VP_REQUEST_URI = "requestVirtualPayment";

    /**
     * 预存款支付
     */
    public static final String TRADE_SERVICE_TYPE_PREPAY = "116709117966088888452400";

    /**
     * 其他
     **/
    public static final String TRADE_SERVICE_TYPE_OTHER = "116705030410458888444789";

    public static final String TRADE_SERVICE_TYPE_SANDBOX = "117362973126498888169498";
    /**
     * 已成功发送至队列
     */
    public static final String PAY_MQ_STATUS_SEND = "1";

    /**
     * 已消费
     */
    public static final String PAY_MQ_STATUS_CONSUMER = "2";
    /**
     * <p>
     * http调用成功
     * </p>
     */
    public static final int HTTP_SUCCESS = 200;
    /**
     * 微信分账支付通知类型-支付
     */
    public static final String PAY_MERCHANTS_STATUS_TRANSACTION_SUCCESS = "TRANSACTION.SUCCESS";
    /**
     * <p>
     * 支付宝分账支付成功状态
     * </p>
     */
    public static final String PAY_ALI_STATUS_TRADE_SUCCESS = "TRADE_SUCCESS";
    /**
     * <p>
     * 支付宝分账合并支付的成功状态
     * </p>
     */
    public static final String PAY_ALI_MERGE_PAY_STATUS_SUCCESS = "FINISHED";
    /**
     * <p>
     * 用该字段判断是否是合并支付
     * </p>
     */
    public static final String PAY_ALI_MERGE_PAY = "merge_pay";

    /**
     * <p>
     * 阿里支付退款成功code
     * </p>
     */
    public static final String PAY_ALI_STATUS_REFUND_SUCCESS_CODE = "10000";


    /**
     * 退款处理常量
     */
    public static final class RefundResponse {

        private RefundResponse() {
        }

        /**
         * 成功
         */
        public static final Integer RESULT_CODE_SUCCESS = 0;
        /**
         * 失败
         */
        public static final Integer RESULT_CODE_FAIL = -1;
        /**
         * 处理中
         */
        public static final Integer RESULT_CODE_PROCESSING = 1;
    }

    /**
     * 支付处理状态
     */
    public static final class PayResponse {
        private PayResponse() {

        }

        /**
         * 成功
         */
        public static final Integer RESULT_CODE_SUCCESS = 0;
        /**
         * 失败
         */
        public static final Integer RESULT_CODE_FAIL = -1;
        /**
         * 处理中
         */
        public static final Integer RESULT_CODE_PROCESSING = 1;
    }


    /**
     * 支付模板类型 父code:1202104271432178888783641
     */
    public static final String DICT_PAYMENT_TMPL_TYPE_SYSTEM = "1202104271432578888451259"; //系统模板
    public static final String DICT_PAYMENT_TMPL_TYPE_CUSTOMIZE = "1202104271433048888167872"; //自定义模板


    /**
     * ICBC 支付方式
     */
    public static final String ICBC_PAYMODE_ALIPAYCODE = "10";
    public static final String ICBC_PAYMODE_WEPAYCODE = "9";
    public static final String ICBC_PAYMODE_UNINOPAYCODE = "13";

    /**
     * ICBC 收单接入方式
     */
    public static final String ICBC_ACCESSTYPE_APP = "5";
    public static final String ICBC_ACCESSTYPE_WXPAYJSAPI = "9";
    public static final String ICBC_ACCESSTYPE_WXPAYMINI = "7";
    public static final String ICBC_ACCESSTYPE_ALIPAYLIFE = "8";

    /**
     * 支付查询结果
     */
    public static final String STATUS_PAYQRY_SUCCESS = "SUCCESS";
    public static final String STATUS_PAYQRY_FAIL = "FAIL";
    public static final String STATUS_PAYQRY_UNKNOWN = "UNKNOWN";


    /**
     * 在线支付集合
     */
    public static final Set<String> ONLINE_PAY_LIST = Sets.newHashSet(TRADE_SERVICE_TYPE_WXPAY_APP, TRADE_SERVICE_TYPE_WXPAY_JSAPI,
            TRADE_SERVICE_TYPE_WXPAY_MINI, TRADE_SERVICE_TYPE_APPLE_APP, TRADE_SERVICE_TYPE_ALIPAY_APP_MERCHANTS,
            TRADE_SERVICE_TYPE_WXPAY_APP_MERCHANTS, TRADE_SERVICE_TYPE_WXPAY_JSAPI_MERCHANTS, TRADE_SERVICE_TYPE_WXPAY_MINI_MERCHANTS,
            TRADE_SERVICE_TYPE_ICBC_MERCHANTS, TRADE_SERVICE_TYPE_WX_VIDEO, TRADE_SERVICE_TYPE_PREPAY);


    /**
     * 支付查询状态
     */
    public static final class PayQryResponse {
        private PayQryResponse() {

        }

        /**
         * 成功
         */
        public static final Integer RESULT_CODE_SUCCESS = 0;
        /**
         * 失败
         */
        public static final Integer RESULT_CODE_FAIL = 1;
        /**
         * 未知
         */
        public static final Integer RESULT_CODE_UNKNOWN = 2;
    }

    /**
     * 退款查询结果
     */
    public static final String STATUS_REFUNDQRY_SUCCESS = "SUCCESS";
    public static final String STATUS_REFUNDQRY_FAIL = "FAIL";
    public static final String STATUS_REFUNDQRY_UNKNOWN = "UNKNOWN";

    /**
     * 退款查询状态
     */
    public static final class RefundQryResponse {
        private RefundQryResponse() {

        }

        /**
         * 成功
         */
        public static final Integer RESULT_CODE_SUCCESS = 0;
        /**
         * 失败
         */
        public static final Integer RESULT_CODE_FAIL = 1;
        /**
         * 未知
         */
        public static final Integer RESULT_CODE_UNKNOWN = 2;
    }

    /**
     * 异常支付订单类型
     */
    public static final String EXCEPTION_PROCESS_TYPE_COMMON = "1";//普通异常订单
    public static final String EXCEPTION_PROCESS_TYPE_UN_CONSUMER = "2";//支付成功未消费订单

    public static final String EXCE_ONE = "1";
    public static final String EXCE_ZERO = "0";

    public static final Map<String, String> EXCE_NBSTATUSS = new HashMap<String, String>() {
        {
            put(EXCE_ONE, "不通过");
            put(EXCE_ZERO, "通过");
        }
    };

    public static final String EXCE_SUCCESSSTATUS_Y = "Y";
    public static final String EXCE_SUCCESSSTATUS_N = "N";

    public static final Map<String, String> EXCE_SUCCESSSTATUS = new HashMap<String, String>() {
        {
            put(EXCE_SUCCESSSTATUS_Y, "成功");
            put(EXCE_SUCCESSSTATUS_N, "失败");
        }
    };

    public static final String IOS_NOTIFICATION_TYPE_REFUND = "REFUND";

    public static final String IOS_RECHARGE_ORDER_REFUND_STATUS = "117060570701708888242422";
    public static final String IOS_RECHARGE_ORDER_REFUND_STATUS_SUCCESS = "117060570838568888888653";
    public static final String IOS_RECHARGE_ORDER_REFUND_STATUS_PROCESSING = "117060571092668888106856";


    public static final String STATUS_CLOSE_SUCCESS = "SUCCESS";
    public static final String STATUS_CLOSE_FAIL = "FAIL";

    public static final String STATUS_CLOSE_RETURN_CODE = "return_code";
    public static final String STATUS_CLOSE_RETURN_MSG = "return_msg";

    public static final String DICT_YES_NO = "yes_no";//是否父类型
    public static final String DICT_YES = "yes_no_yes";//是
    public static final String DICT_NO = "yes_no_no";//否

}
