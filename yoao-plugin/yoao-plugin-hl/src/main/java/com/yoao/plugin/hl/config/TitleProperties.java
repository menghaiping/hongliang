package com.yoao.plugin.hl.config;

import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.boot.common.RuntimeConfigValues;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 标题相关配置信息
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.title")
public class TitleProperties implements RuntimeConfigValues {

    /**
     * 标题导入模板下载地址
     */
    private static final String DOWNLOAD_TEMPLATE_URL_KEY = "app.title.downloadTemplateUrl";

    /**
     * 员工编码下载模板地址
     */
    private static final String DOWNLOAD_EMPLOYEE_CODE_URL_KEY = "app.title.downloadEmployeeCodeUrl";

    /**
     * 客户用户ID下载模板地址
     */
    private static final String DOWNLOAD_CUSTOMER_USER_ID_URL_KEY = "app.title.downloadCustomerUserIdUrl";

    /**
     * 投票默认分享海报地址
     */
    private static final String POSTER_DEFAULT_URL_KEY = "app.title.posterDefaultUrl";

    /**
     * 兑换填空题模板下载地址
     */
    private static final String DOWNLOAD_TEMPLATE_EXCHANGE_FILL_URL_KEY = "app.title.downloadTemplateExchangeFillUrl";

    /**
     * 批量新增标题模板下载地址
     */
    private static final String DOWNLOAD_TEMPLATE_BATCH_ADD_TITLE_URL_KEY = "app.title.downloadTemplateBatchAddTitleUrl";

    /**
     * 标题Excel模板下载地址
     */
    private static final String DOWNLOAD_TEMPLATE_EXCEL_URL_KEY = "app.title.downloadTemplateExcelUrl";

    /**
     * 智能校验答案地址
     */
    private static final String SMART_CHECK_ANSWER_KEY = "app.title.smartCheckAnswer";

    /**
     * 投票编码
     */
    private static final String VOTE_CODE_KEY = "app.title.voteCode";

    /**
     * AI评分地址
     */
    private static final String GRADE_AI_URL_KEY = "app.title.gradeAIUrl";

    /**
     * AI评分Key
     */
    private static final String GRADE_AI_KEY_KEY = "app.title.gradeAIKey";

    /**
     * AI裁剪文档Key
     */
    private static final String AI_TRIM_DOC_KEY_KEY = "app.title.aiTrimDocKey";

    /**
     * AI裁剪文档AppId
     */
    private static final String AI_TRIM_DOC_APP_ID_KEY = "app.title.aiTrimDocAppId";

    /**
     * AI解析文档Key
     */
    private static final String AI_ANALYZE_DOC_KEY_KEY = "app.title.aiAnalyzeDocKey";

    /**
     * AI解析文档AppId
     */
    private static final String AI_ANALYZE_DOC_APP_ID_KEY = "app.title.aiAnalyzeDocAppId";

    /**
     * 评分方式
     */
    private static final String GRADE_WAY_KEY = "app.title.gradeWay";

    private final RuntimeConfigStore runtimeConfigStore;

    public TitleProperties(RuntimeConfigStore runtimeConfigStore) {
        this.runtimeConfigStore = runtimeConfigStore;
    }

    /**
     * 按配置键读取运行时值。
     */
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

    public String getDownloadTemplateUrl() {
        return get(DOWNLOAD_TEMPLATE_URL_KEY);
    }

    public String getDownloadEmployeeCodeUrl() {
        return get(DOWNLOAD_EMPLOYEE_CODE_URL_KEY);
    }

    public String getDownloadCustomerUserIdUrl() {
        return get(DOWNLOAD_CUSTOMER_USER_ID_URL_KEY);
    }

    public String getPosterDefaultUrl() {
        return get(POSTER_DEFAULT_URL_KEY);
    }

    public String getDownloadTemplateExchangeFillUrl() {
        return get(DOWNLOAD_TEMPLATE_EXCHANGE_FILL_URL_KEY);
    }

    public String getDownloadTemplateBatchAddTitleUrl() {
        return get(DOWNLOAD_TEMPLATE_BATCH_ADD_TITLE_URL_KEY);
    }

    public String getDownloadTemplateExcelUrl() {
        return get(DOWNLOAD_TEMPLATE_EXCEL_URL_KEY);
    }

    public String getSmartCheckAnswer() {
        return get(SMART_CHECK_ANSWER_KEY);
    }

    public String getVoteCode() {
        return get(VOTE_CODE_KEY);
    }

    public String getGradeAIUrl() {
        return get(GRADE_AI_URL_KEY);
    }

    public String getGradeAIKey() {
        return get(GRADE_AI_KEY_KEY);
    }

    public String getAiTrimDocKey() {
        return get(AI_TRIM_DOC_KEY_KEY);
    }

    public String getAiTrimDocAppId() {
        return get(AI_TRIM_DOC_APP_ID_KEY);
    }

    public String getAiAnalyzeDocKey() {
        return get(AI_ANALYZE_DOC_KEY_KEY);
    }

    public String getAiAnalyzeDocAppId() {
        return get(AI_ANALYZE_DOC_APP_ID_KEY);
    }

    public int getGradeWay() {
        String value = get(GRADE_WAY_KEY);
        if (!StringUtils.hasText(value)) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public RuntimeConfigStore getRuntimeConfigStore() {
        return runtimeConfigStore;
    }
}
