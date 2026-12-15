package com.yoao.boot.message.config;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.message")
public class MessageProperties {

    private boolean enabled = true;

    private final Sms sms = new Sms();

    private final WechatOfficialAccount wechatOfficialAccount = new WechatOfficialAccount();

    private final WechatMiniProgram wechatMiniProgram = new WechatMiniProgram();

    private final Email email = new Email();

    private final Map<String, Template> templates = new LinkedHashMap<String, Template>();

    @Data
    public static class Sms {

        private boolean enabled = true;

        private String provider = "volcengine";


        private final Aliyun aliyun = new Aliyun();

        private final Volcengine volcengine = new Volcengine();
    }

    @Data
    public static class Aliyun {

        private String accessKeyId;

        private String accessKeySecret;

        private String regionId = "cn-hangzhou";

        private String endpoint = "dysmsapi.aliyuncs.com";

        private String signName;
    }

    @Data
    public static class Volcengine {

        private String accessKey;

        private String secretKey;

        private String smsAccount;

        private String region = "cn-north-1";

        private String service = "volcSMS";

        private String endpoint = "https://sms.volcengineapi.com";

        private String path = "/";

        private String action = "SendSms";

        private String version = "2020-01-01";

        private String signName;

        private String payloadTemplate =
            "{\"PhoneNumbers\":[\"${phone}\"],\"SignName\":\"${signName}\",\"TemplateCode\":\"${templateCode}\",\"TemplateParam\":${templateParamsJson}}";
    }

    @Data
    public static class WechatOfficialAccount {

        private boolean enabled = true;

        private String appId;

        private String appSecret;

        private String tokenUrl = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s";

        private String sendUrl = "https://api.weixin.qq.com/cgi-bin/message/template/send?access_token=%s";
    }

    @Data
    public static class WechatMiniProgram {

        private boolean enabled = true;

        private String appId;

        private String appSecret;

        private String tokenUrl = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s";

        private String sendUrl = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=%s";
    }

    @Data
    public static class Email {

        private boolean enabled = true;

        private String from;

        private String replyTo;
    }

    @Data
    public static class Template {

        private final SmsTemplate sms = new SmsTemplate();

        private final WechatOfficialAccountTemplate wechatOfficialAccount = new WechatOfficialAccountTemplate();

        private final WechatMiniProgramTemplate wechatMiniProgram = new WechatMiniProgramTemplate();

        private final EmailTemplate email = new EmailTemplate();
    }

    @Data
    public static class SmsTemplate {

        private String provider;

        private String signName;

        private String templateCode;

        private String content;

        private String contentParamName = "content";

        private Map<String, String> extraParams = new LinkedHashMap<String, String>();
    }

    @Data
    public static class WechatOfficialAccountTemplate {

        private String templateId;

        private String url;

        private String miniProgramAppId;

        private String miniProgramPagePath;

        private Map<String, String> data = new LinkedHashMap<String, String>();
    }

    @Data
    public static class WechatMiniProgramTemplate {

        private String templateId;

        private String page;

        private String miniprogramState = "formal";

        private String lang = "zh_CN";

        private Map<String, String> data = new LinkedHashMap<String, String>();
    }

    @Data
    public static class EmailTemplate {

        private String subject;

        private String content;

        private boolean html = true;

        private String from;

        private String replyTo;
    }
}