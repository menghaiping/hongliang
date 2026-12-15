package com.yoao.boot.message.model;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;

/**
 * 运行时消息模板定义。
 * 该对象只承载模板结构和代码默认值，不再承担配置文件绑定职责。
 */
public final class MessageTemplateDefinition {

    private MessageTemplateDefinition() {
    }

    /**
     * 统一消息模板定义。
     */
    @Data
    public static class Template {

        /**
         * 短信模板定义。
         */
        private final SmsTemplate sms = new SmsTemplate();

        /**
         * 微信公众号模板定义。
         */
        private final WechatOfficialAccountTemplate wechatOfficialAccount = new WechatOfficialAccountTemplate();

        /**
         * 微信小程序模板定义。
         */
        private final WechatMiniProgramTemplate wechatMiniProgram = new WechatMiniProgramTemplate();

        /**
         * 邮件模板定义。
         */
        private final EmailTemplate email = new EmailTemplate();
    }

    /**
     * 短信模板定义。
     */
    @Data
    public static class SmsTemplate {

        /**
         * 历史模板级短信服务商，仅用于兼容旧运行时配置。
         */
        private String provider;

        /**
         * 历史模板级短信签名，仅用于兼容旧运行时配置。
         */
        private String signName;

        /**
         * 短信模板编码。
         */
        private String templateCode;

        /**
         * 短信内容模板。
         */
        private String content;

        /**
         * 短信内容参数名。
         */
        private String contentParamName = "content";

        /**
         * 额外模板参数。
         */
        private Map<String, String> extraParams = new LinkedHashMap<String, String>();
    }

    /**
     * 微信公众号模板定义。
     */
    @Data
    public static class WechatOfficialAccountTemplate {

        /**
         * 微信公众号模板 ID。
         */
        private String templateId;

        /**
         * 模板点击跳转地址。
         */
        private String url;

        /**
         * 关联小程序 AppId。
         */
        private String miniProgramAppId;

        /**
         * 关联小程序页面路径。
         */
        private String miniProgramPagePath;

        /**
         * 模板数据定义。
         */
        private Map<String, String> data = new LinkedHashMap<String, String>();
    }

    /**
     * 微信小程序模板定义。
     */
    @Data
    public static class WechatMiniProgramTemplate {

        /**
         * 微信小程序模板 ID。
         */
        private String templateId;

        /**
         * 跳转页面路径。
         */
        private String page;

        /**
         * 小程序跳转环境。
         */
        private String miniprogramState = "formal";

        /**
         * 模板语言。
         */
        private String lang = "zh_CN";

        /**
         * 模板数据定义。
         */
        private Map<String, String> data = new LinkedHashMap<String, String>();
    }

    /**
     * 邮件模板定义。
     */
    @Data
    public static class EmailTemplate {

        /**
         * 邮件主题。
         */
        private String subject;

        /**
         * 邮件内容。
         */
        private String content;

        /**
         * 是否为 HTML 邮件。
         */
        private boolean html = true;

        /**
         * 模板级发件人。
         */
        private String from;

        /**
         * 模板级回复地址。
         */
        private String replyTo;
    }
}