package com.yoao.boot.constant;

import java.nio.charset.Charset;

/**
 * @Auther: admin
 * @Date: 2026/6/30 13:12
 * @Description: GlobalConstant 全局常量
 */
public class GlobalConstant {

    public interface Number {
        int THOUSAND_INT = 1000;
        int TWO_THOUSAND_INT = 2000;
        int TEN_THOUSAND_INT = 10000;
        int HUNDRED_INT = 100;
        int HUNDRED_TWENTY_INT = 120;
        int TWO_HUNDRED_INT = 200;
        int FIVE_HUNDRED_INT = 500;
        int ZERO_INT = 0;
        int ONE_INT = 1;
        int TWO_INT = 2;
        int THREE_INT = 3;
        int FOUR_INT = 4;
        int FIVE_INT = 5;
        int SIX_INT = 6;
        int SEVEN_INT = 7;
        int EIGHT_INT = 8;
        int NINE_INT = 9;
        int TEN_INT = 10;
        int TWELVE_INT = 12;
        int FOURTEEN_INT = 14;
        int EIGHTEEN_INT = 18;
        int TWENTY_INT = 20;
        int TWENTY_FOUR_INT = 24;
        int SIXTY_INT = 60;
        int FIFTY_SEVEN_INT = 57;
        int HUNDRED_EIGHTY_ONE_INT = 181;
        int TWENTY_ONE_ONE_INT = 21;
        int THIRTY_INT = 30;
        int FIVE_THOUSAND_INT = 5000;
        int EIGHTY_INT = 80;
        int NINTY_INT = 90;
        int NINE_THOUSAND_NINE_NINETY_NINE_INT = 999;
        int FOUR_TY_SIX_INT = 46;
        int FORTY_FIVE_INT = 45;
        int FIFTY_THIRTY_FOUR = 34;
        int FIFTY_INT = 50;
        int FIFTY_FIVE_INT = 55;
        int FIFTY_THIRTY_SIX = 36;
        int FIFTY_THIRTY_SEVEN = 37;
        long ZERO_LONG = 0L;
        long ONE_LONG = 1L;
        long TWO_LONG = 2L;
        long THREE_LONG = 3L;
        long FOUR_LONG = 4L;
        long FIVE_LONG = 5L;
        long SIX_LONG = 6L;
        long SEVEN_LONG = 7L;
        long EIGHT_LONG = 8L;
        long NINE_LONG = 9L;
        long TEN_LONG = 10L;
        long TWELVE_LONG = 12L;
        long FIFTY_LONG = 50L;
        long HUNDRED_LONG = 100L;
        long TWO_HUNDRED_LONG = 200L;
        long THREE_HUNDRED_LONG = 300L;
        long FIVE_HUNDRED_LONG = 500L;
        long THOUSAND_LONG = 1000L;
        long TEN_THOUSAND_LONG = 10000L;
        long FIFTEEN_LONG = 15L;
        long THIRTY_LONG = 30L;
        long SIXTY_LONG = 60L;
        long TWO_HUNDRED_THOUSAND_LONG = 200000L;
        int FIFTY_THOUSAND_INT = 50000;

        long TWENTY_LONG = 20L;

        long NINTY_ONE_LONG = 91L;

        long THREE_HUNDRED_SIXTY_FIVE = 365L;
    }

    public interface Env {
        String DEV = "dev";
        String TEST = "test";
        String PRE = "pre";
        String PROD = "prod";
    }

    /**
     * 默认归属线编码
     */
    String DEFAULT_OWNERSHIP_LINE_CODE = "default";

    /**
     * 热刷新配置键：跳过短信验证码校验的手机号白名单，多个用英文逗号分隔
     */
    public static final String SMS_CODE_SKIP_PHONES_KEY = "app.auth.sms.skip-verify-phones";
    /*** 默认公共第一级父code */
    public static final String DEFAULT_PARENT_CODE = "0";

    public static final String X_FORWARDED_FOR = "X-Forwarded-For";

    public static final String HTTP_X_FORWARDED_FOR = "HTTP_X_FORWARDED_FOR";

    public static final String REMOTE_ADDR = "remote-addr";

    /**
     * 系统常量
     */
    public interface Sys {


        /**
         * User session key.
         */
        public static final String TOKEN_AUTH_KEY = "_TOKEN_AUTH_KEY";

        /**
         * User menus key.
         */
        public static final String USER_MENUS = "_USER_MENUS";

        public static final String FEIGN_HEADER_KEY = "x-internal";

        public static final String PUBLIC_ACCESS = "access";

        /**
         * UTF-8字符集
         **/
        public static final String UTF8 = "UTF-8";

        public static final Charset CHARSET_UTF8 = Charset.forName(UTF8);

        public static final String ACCEPT_LANGUAGE = "Accept-Language";
        public static final String ACCEPT_LANGUAGE_ZH_CN = "zh-CN";
    }

    /**
     * The class Symbol.
     */
    public static final class Symbol {
        private Symbol() {
        }

        /**
         * The constant COMMA.
         */
        public static final String COMMA = ",";
        public static final String SPOT = ".";
        public static final String SPOT_REGULAR = "\\.";
        public static final String SEMICOLON = ";";
        public static final String SEMICOLON_ZH = "；";

        /**
         * The constant UNDER_LINE.
         */
        public final static String UNDER_LINE = "_";
        /**
         * The constant UNDER_LINE_ZERO.
         * 冗余code初始后缀编码
         */
        public final static String UNDER_LINE_ZERO = "_0";
        /**
         * The constant PER_CENT.
         */
        public final static String PER_CENT = "%";
        /**
         * The constant AT.
         */
        public final static String AT = "@";
        /**
         * The constant PIPE.
         */
        public final static String PIPE = "||";
        public final static String SHORT_LINE = "-";
        public final static String SPACE = " ";
        public final static String SLASH = "/";
        public final static String MH = ":";
        public final static String CHINESE_MH = "：";
        public final static String BAR = "|";
        public final static String COMMA_BAR = COMMA + BAR;
        public final static String COMMA_BAR_REGULAR = COMMA + "\\" + BAR;
        public final static String STAR = "*";
        public final static String TILDE = "~";
        public final static String SHORT_UNDERLINE = "_";
        public final static String STOP_SIGN = "、";
        public final static String LEFT_BIG_BOAST = "{";
        public final static String RIGHT_BIG_BOAST = "}";
        public final static String LEFT_MIDDLE_BOAST = "[";
        public final static String RIGHT_MIDDLE_BOAST = "]";

        public final static String CURRENCY_SYMBOL_RMB = "￥";
    }

}
