package com.yoao.boot.common;

import com.yoao.boot.code.CodeSequenceProviders;
import com.yoao.boot.utils.DateUtil;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.BiFunction;

public enum CodeGenerator {

    ORDER("O", "0002"),
    COURSE_HOUR("1", "0003"),
    CUSTOMER_WITNESS("1", "0004"),
    COURSE_TABLE_DTL("1", "0005"),
    COURSE("K", 11),
    COURSE_TABLE("KB", 12),
    CUSTOMER_BOOK_COURSE("YK", 12),
    TAG("1", "10006"),
    TAG_CATEGORY("1", "10007"),
    CUSTOMER_TYPE_CODE("1", "10008"),
    REPORT_DATASOURCE_CODE("1","10009"),
    REPORT_DICT_CODE("1","10010"),
    REPORT_MIGRATION_TASK_CODE("1","10011"),
    REPORT_MIGRATION_TASK_DTL_CODE("1","10012"),
    REPORT_MIGRATION_TASK_EXEC_CODE("1","10013"),
    REPORT_CODE("1","10014"),
    REPORT_DATASET_CODE("1","10015"),

    DICT("", "0001"),
    MENU("", "0002"),
    ORG("", "0003"),
    POST("", "0004"),
    ROLE("", "0005"),
    DATA_ROLE("DR", 12),
    USER("SY", 5),
    TEACHER_USER("TSY", 6),

    CONFIG("C", "0009"),

    APP_CLIENT("C", "0010"),

    TEACHER("T", 11),
    COMMENT_COURSE("", "0007"),
    COMMENT_TEACHER("", "0008"),


    CUSTOMER_CODE("S", 11),
    CUSTOMER_INFO_CODE("1", "2002"),
    CUSTOMER_BELONG_CODE("1", "2003"),
    COMMENT_TAG("", "2004"),


    ORDER_CODE("G", 11),
    ORDER_DTL_CODE("O", 12),
    ORDER_DTL_COURSE_CODE("1", "3003"),
    ORDER_VOUCHER_CODE("1", "3004"),
    ORDER_BELONG_CODE("1", "3005"),

    CUSTOMER_COURSE_CODE("1", "3006"),
    CUSTOMER_COURSE_BK_CODE("BK", 12),
    CUSTOMER_COURSE_COUNT_CODE("1", "3007"),

    SALARY_STANDARDS_CODE("1", "3009"),

    SALARY_CODE("GZ", 12),
    SALARY_DTL_CODE("1", "3011"),

    FOLLOW_UP_CODE("FU", "3012"),

    CUSTOMER_EXTEND_CODE("1", "3013"),

    ADVERTISING_CODE("1", "3014"),

    ADVERTISING_DTL_CODE("1", "3015"),

    CUSTOMER_SUBSCRIBE_CODE("1", "3016"),

    READING_CODE("1", "3017"),

    READING_MANUSCRIPT_CODE("1", "3018"),

    READING_SOUNDTRACK_CODE("1", "3019"),

    READING_DAILY_CODE("1", "3020"),

    CUSTOMER_ORG_CODE("1", "3021"),

    DEFAULT_SHORT_CODE("S", 11),

    CUSTOMER_MESSAGE_SUBSCRIPTION_CODE("1", "3022"),

    CUSTOMER_STAGE_LOG_CODE("1", "3023"),

    CUSTOMER_POOL_LOG_CODE("1", "3024"),

    CRM_CONFIG_CODE("1", "3025"),

    CUSTOMER_OPPORTUNITY_CODE("1", "3026"),

    CUSTOMER_SHARE_RECORD_CODE("1", "3027"),

    CUSTOMER_BELONG_LOG_CODE("1", "3031"),

    COMMISSION_CONFIG_BASIC_CODE("1", "3028"),

    COMMISSION_CONFIG_DETAIL_CODE("1", "3029"),

    COMMISSION_GRANT_CODE("1", "3030"),

    COMMISSION_PREPARE_CODE("1", "3032"),
    COMMISSION_RECORD_DETAIL_CODE("1", "3033"),
    COMMISSION_RECORD_CODE("1", "3034"),
    RULE_ELEMENT("RE", 12),
    RULE_ELEMENT_SOURCE("RS", 12),
    RULE_DEFINITION("RD", 12),
    ANALYSIS_TASK("AT", 12),
    ANALYSIS_TAG_SINK("TS", 12),
    ANALYSIS_EVENT_TRIGGER("ET", 12),
    ANALYSIS_EVENT_RECORD("ER", 12),
    MARKETING_ACTION("MA", 12),

    FOOT_PRINT_CODE("1", "3028"),

    READING_ANALYSIS_CODE("1", "3035"),

    STATEMENT_CODE("1", "3036"),

    // ========== 题库相关编码 ==========
    TITLE_BANK_TITLE_CODE("TM", 12),
    TITLE_BANK_TITLE_VERSION_CODE("1", "5030"),
    TITLE_BANK_TITLE_OPTION_CODE("1", "5001"),
    TITLE_BANK_TITLE_ANSWER_CODE("1", "5002"),
    TITLE_BANK_TITLE_TAG_CODE("1", "5003"),
    TITLE_BANK_TITLE_CUSTOMER_ANSWER_CODE("1", "5004"),
    TITLE_BANK_BANNER_CODE("1", "5005"),
    TITLE_BANK_VOTE_CODE("1", "5031"),
    TITLE_BANK_VOTE_VERSIONS_CODE("1", "5006"),
    TITLE_BANK_VOTE_OPTION_RELEVANCE_CODE("1", "5007"),
    TITLE_BANK_VOTE_IDENTITY_CODE("1", "5008"),
    TITLE_BANK_PAPER_CODE("SJ", 12),
    TITLE_BANK_PAPER_VERSIONS_CODE("1", "5009"),
    TITLE_BANK_PAPER_DTL_CODE("1", "5010"),
    TITLE_BANK_PAPER_CUSTOMER_CODE("1", "5011"),
    TITLE_BANK_PAPER_CUSTOMER_ANSWER_CODE("1", "5012"),
    TITLE_BANK_PAPER_DTL_CUSTOMER_RANDOM("1", "5013"),
    TITLE_BANK_PAPER_RECOMMEND_STUDY("1", "5014"),
    TITLE_BANK_QUESTION_TRACKING_CODE("1", "5032"),
    TITLE_BANK_QUESTION_TRACKING_DTL_CODE("1", "5015"),
    TITLE_BANK_PLAN_TASK_RELEVANCE_COURSE_CODE("1", "5016"),
    TITLE_BANK_SURVEY_VOTE_CODE("DY", 12),
    TITLE_BANK_SURVEY_VOTE_VERSIONS_CODE("1", "5017"),
    TITLE_BANK_SURVEY_VOTE_DTL_CODE("1", "5018"),
    TITLE_BANK_SURVEY_VOTE_DTL_OPTION_CODE("1", "5019"),
    TITLE_BANK_SURVEY_VOTE_MATRIX_CODE("1", "5020"),
    TITLE_BANK_SURVEY_VOTE_PAGE_CODE("1", "5021"),
    TITLE_BANK_SURVEY_VOTE_CUSTOMER_CODE("1", "5022"),
    TITLE_BANK_SURVEY_VOTE_CUSTOMER_TITLE_CODE("1", "5023"),
    TITLE_BANK_SURVEY_VOTE_CUSTOMER_ANSWER_CODE("1", "5024"),
    TITLE_BLANK_EXCHANGE_CODE("1", "5025"),
    TITLE_BLANK_CUSTOMER_PUSH_HIS("1", "5026"),
    PAPER_PUSH_HIS_CODE("1", "5027"),
    TITLE_BANK_BACKGROUND_PUSH("1", "5028"),
    TITLE_BANK_BACKGROUND_PUSH_DTL("1", "5029"),

    PAYMENT_LOG("1", "3037"),

    STUDY_ONLINE_DO_CODE("M",12),

    STUDY_ONLINE_ARTICLE_DO_CODE("1", "3039"),

    //线上学习专栏表
    ONLINE_STUDY_COLUMN_DO_CODE("1", "3040"),

    //线上学习音视频表
    ONLINE_STUDY_VIDEO_DO_CODE("1", "3041"),

    //展示类目配置
    CATEGORY_DISPLAY_CONFIG_CODE("1", "3042"),
    //展示类目
    CATEGORY_DISPLAY_CODE("1", "3043"),
    //展示类目关联对象
    CATEGORY_DISPLAY_ENTITY_CODE("1", "3044"),

    ORDER_TRADE_DTL_CODE("1", "3045"),

    ORDER_TRADE_CODE("1", "3046"),

    CUSTOMER_ONLINE_STUDY_CODE("1", "3047"),
    CUSTOMER_ONLINE_STUDY_LOG_CODE("QX", 12),

    //客户线上学习记录表
    CUSTOMER_ONLINE_STUDY_LEARN_CODE("1", "3048"),

    //线上学习收藏表
    ONLINE_STUDY_COLLECT_CODE("1", "3049"),

    //讲师
    LECTURER_CODE("JN", 12),
    //素材
    MATERIAL_MANAGEMENT_CODE("SC", 12),
    ;

    private static final int DEFAULT_RANDOM_LENGTH = 6;

    private static final SecureRandom RANDOM = new SecureRandom();

    private String prefix = "";

    private String encode = "";

    private Integer length = 0;

    private BiFunction<? super String, ? super String, ? extends String> mapper = MapperHolder.DEFAULT_MAPPER;

    CodeGenerator(String prefix, String encode) {
        this.prefix = nullToEmpty(prefix);
        this.encode = nullToEmpty(encode);
    }

    CodeGenerator(String prefix, Integer length) {
        this.prefix = nullToEmpty(prefix);
        this.length = length;
    }

    public String getCode() {
        return buildCode(this.prefix);
    }

    public String getShortCode() {
        String date = DateUtil.localDateToString(LocalDateTime.now(), DateUtil.SHORT_DATE);
        String key = name() + ":" + date;

        long seq = CodeSequenceProviders.next(this.prefix, key, Duration.ofDays(1));

        int surplusLength = this.length - prefix.length() - date.length();
        if (surplusLength <= 0) {
            return "";
        }

        return prefix + date + String.format("%0" + surplusLength + "d", seq);
    }

    public String getSeqShortCode() {
        String key = name();
        long seq = CodeSequenceProviders.next(this.prefix, key, null);
        int surplusLength = this.length - prefix.length();
        if (surplusLength <= 0) {
            return "";
        }

        return prefix + String.format("%0"+surplusLength+"d", seq);
    }

    public String getPrefix() {
        return prefix;
    }

    private String buildCode(String prefix) {
        return normalizeResult(this.mapper.apply(nullToEmpty(prefix), this.encode));
    }

    public static String createNumberCode(int length) {
        if (length <= 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(RANDOM.nextInt(10));
        }
        return builder.toString();
    }

    public static String normalizeResult(String value) {
        return value == null ? "" : value.trim();
    }

    private static final class MapperHolder {

        private static final BiFunction<? super String, ? super String, ? extends String> DEFAULT_MAPPER = (prefix, encode) -> {
            StringBuilder builder = new StringBuilder();
            builder.append(nullToEmpty(prefix))
                    .append(System.currentTimeMillis())
                    .append(nullToEmpty(encode))
                    .append(createNumberCode(DEFAULT_RANDOM_LENGTH));
            return builder.toString();
        };
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public static void main(String[] args) {
        System.out.println(DEFAULT_SHORT_CODE.getShortCode());
    }
}
