package com.yoao.plugin.hl.config;

import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.boot.common.RuntimeConfigValues;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Data
@Component
@ConfigurationProperties(prefix = "app.msg.template.mini-program")
public class MsgProperties implements RuntimeConfigValues {

    /**
     * 课程表消息模板ID配置键
     */
    private static final String KEY_COURSE_TABLE_TEMPLATE_ID = "app.msg.template.mini-program.courseTable.templateId";
    /**
     * 课程表消息跳转页面配置键
     */
    private static final String KEY_COURSE_TABLE_PAGE = "app.msg.template.mini-program.courseTable.page";
    /**
     * 课程表消息参数配置键
     */
    private static final String KEY_COURSE_TABLE_PARAMS = "app.msg.template.mini-program.courseTable.params";

    /**
     * 取消预约消息模板ID配置键
     */
    private static final String KEY_BOOK_CANCEL_TEMPLATE_ID = "app.msg.template.mini-program.bookCancel.templateId";
    /**
     * 取消预约消息跳转页面配置键
     */
    private static final String KEY_BOOK_CANCEL_PAGE = "app.msg.template.mini-program.bookCancel.page";
    /**
     * 取消预约消息参数配置键
     */
    private static final String KEY_BOOK_CANCEL_PARAMS = "app.msg.template.mini-program.bookCancel.params";

    /**
     * 预约成功消息模板ID配置键
     */
    private static final String KEY_BOOK_SUCCESS_TEMPLATE_ID = "app.msg.template.mini-program.bookSuccess.templateId";
    /**
     * 预约成功消息跳转页面配置键
     */
    private static final String KEY_BOOK_SUCCESS_PAGE = "app.msg.template.mini-program.bookSuccess.page";
    /**
     * 预约成功消息参数配置键
     */
    private static final String KEY_BOOK_SUCCESS_PARAMS = "app.msg.template.mini-program.bookSuccess.params";

    /**
     * 下单成功消息模板ID配置键
     */
    private static final String KEY_ORDER_SUCCESS_TEMPLATE_ID = "app.msg.template.mini-program.orderSuccess.templateId";
    /**
     * 下单成功消息跳转页面配置键
     */
    private static final String KEY_ORDER_SUCCESS_PAGE = "app.msg.template.mini-program.orderSuccess.page";
    /**
     * 下单成功消息参数配置键
     */
    private static final String KEY_ORDER_SUCCESS_PARAMS = "app.msg.template.mini-program.orderSuccess.params";

    private final RuntimeConfigStore runtimeConfigStore;

    public MsgProperties(RuntimeConfigStore runtimeConfigStore) {
        this.runtimeConfigStore = runtimeConfigStore;
    }

    @Override
    public String get(String key) {
        if (!StringUtils.hasText(key)) {
            return null;
        }
        String runtimeValue = runtimeConfigStore.get(key.trim());
        if (StringUtils.hasText(runtimeValue)) {
            return runtimeValue.trim();
        }
        return "";
    }

    // ==================== 课程表消息 ====================

    public String getCourseTableTemplateId() {
        return get(KEY_COURSE_TABLE_TEMPLATE_ID);
    }

    public String getCourseTablePage() {
        return get(KEY_COURSE_TABLE_PAGE);
    }

    public String getCourseTableParams() {
        return get(KEY_COURSE_TABLE_PARAMS);
    }

    // ==================== 取消预约消息 ====================

    public String getBookCancelTemplateId() {
        return get(KEY_BOOK_CANCEL_TEMPLATE_ID);
    }

    public String getBookCancelPage() {
        return get(KEY_BOOK_CANCEL_PAGE);
    }

    public String getBookCancelParams() {
        return get(KEY_BOOK_CANCEL_PARAMS);
    }

    // ==================== 预约成功消息 ====================

    public String getBookSuccessTemplateId() {
        return get(KEY_BOOK_SUCCESS_TEMPLATE_ID);
    }

    public String getBookSuccessPage() {
        return get(KEY_BOOK_SUCCESS_PAGE);
    }

    public String getBookSuccessParams() {
        return get(KEY_BOOK_SUCCESS_PARAMS);
    }

    // ==================== 下单成功消息 ====================

    public String getOrderSuccessTemplateId() {
        return get(KEY_ORDER_SUCCESS_TEMPLATE_ID);
    }

    public String getOrderSuccessPage() {
        return get(KEY_ORDER_SUCCESS_PAGE);
    }

    public String getOrderSuccessParams() {
        return get(KEY_ORDER_SUCCESS_PARAMS);
    }

}