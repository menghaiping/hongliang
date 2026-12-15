package com.yoao.boot.message.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.MessageTemplateDefinition;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.model.MessageChannelRequest;
import com.yoao.boot.message.model.MessageSendRequest;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 消息模板解析器。
 * 业务模板配置统一从运行时热刷新配置读取，不再回退到配置文件中的模板定义。
 */
@Component
public class MessageTemplateResolver {

    /**
     * 消息运行时配置读取器。
     */
    private final MessageRuntimeConfig runtimeConfig;

    public MessageTemplateResolver(MessageRuntimeConfig runtimeConfig) {
        this.runtimeConfig = runtimeConfig;
    }

    /**
     * 解析统一消息请求为具体渠道请求。
     */
    public ChannelMessageSendRequest resolve(MessageSendRequest request, MessageChannelRequest channelRequest) {
        if (request == null) {
            throw new BizException("消息发送请求不能为空");
        }
        if (channelRequest == null || channelRequest.getChannel() == null) {
            throw new BizException("消息渠道请求不能为空");
        }
        String templateKey = requireText(request.getTemplateKey(), "消息模板标识不能为空");
        String recipient = requireText(channelRequest.getRecipient(), "消息接收人不能为空");
        MessageTemplateDefinition.Template template = resolveTemplate(templateKey);
        if (template == null) {
            throw new BizException("消息模板未配置：" + templateKey);
        }
        switch (channelRequest.getChannel()) {
            case SMS:
                return resolveSms(templateKey, request, channelRequest, template.getSms(), recipient);
            case WECHAT_OFFICIAL_ACCOUNT:
                return resolveWechatOfficialAccount(templateKey, request, channelRequest, template.getWechatOfficialAccount(), recipient);
            case WECHAT_MINI_PROGRAM:
                return resolveWechatMiniProgram(templateKey, request, channelRequest, template.getWechatMiniProgram(), recipient);
            case EMAIL:
                return resolveEmail(templateKey, request, channelRequest, template.getEmail(), recipient);
            default:
                throw new BizException("不支持的消息渠道：" + channelRequest.getChannel().getCode());
        }
    }

    /**
     * 解析短信模板。
     */
    private ChannelMessageSendRequest resolveSms(String templateKey,
                                                 MessageSendRequest request,
                                                 MessageChannelRequest channelRequest,
                                                 MessageTemplateDefinition.SmsTemplate template,
                                                 String recipient) {
        Map<String, String> context = buildContext(request, channelRequest);
        Map<String, String> templateParams = new LinkedHashMap<String, String>();
        if (template.getExtraParams() != null) {
            templateParams.putAll(renderMap(template.getExtraParams(), context));
        }
        templateParams.putAll(renderMap(resolveRuntimeMap(
            templateProperty(templateKey, "sms", "extra-params."),
            templateProperty(templateKey, "sms", "extraParams.")
        ), context));
        if (request.getParams() != null) {
            templateParams.putAll(request.getParams());
        }
        templateParams.putAll(extractPrefixed(channelRequest.getAttributes(), "param."));

        String content = firstNonBlank(
            channelRequest.getAttributes().get("content"),
            runtimeConfig.getString(templateProperty(templateKey, "sms", "content")),
            template.getContent()
        );
        String contentParamName = defaultIfBlank(
            firstNonBlank(
                channelRequest.getAttributes().get("contentParamName"),
                runtimeConfig.getString(
                    templateProperty(templateKey, "sms", "content-param-name"),
                    templateProperty(templateKey, "sms", "contentParamName")
                ),
                template.getContentParamName()
            ),
            "content"
        );
        String renderedContent = renderOptional(content, context);
        Set<String> contentParamKeys = extractTemplatePlaceholders(content);
        if (!contentParamKeys.isEmpty()) {
            mergeContentTemplateParams(templateParams, contentParamKeys, context);
        } else if (StringUtils.hasText(content)) {
            templateParams.put(contentParamName, renderedContent);
        }

        ChannelMessageSendRequest resolved = base(channelRequest, templateKey, recipient, MessageChannel.SMS);
        String provider = firstNonBlank(
            channelRequest.getProvider(),
            channelRequest.getAttributes().get("provider"),
            runtimeConfig.getString(smsProperty("provider")),
            runtimeConfig.getString(templateProperty(templateKey, "sms", "provider")),
            template.getProvider()
        );
        resolved.setProvider(provider);
        resolved.setSignName(requireText(
            resolveSmsSignName(provider, templateKey, channelRequest, template),
            "短信签名不能为空"
        ));
        resolved.setTemplateCode(requireText(
            firstNonBlank(
                channelRequest.getAttributes().get("templateCode"),
                runtimeConfig.getString(
                    templateProperty(templateKey, "sms", "template-code"),
                    templateProperty(templateKey, "sms", "templateCode")
                ),
                template.getTemplateCode()
            ),
            "短信模板编码不能为空"
        ));
        resolved.setContent(renderedContent);
        resolved.setContentParamName(contentParamName);
        resolved.setParams(templateParams);
        return resolved;
    }

    /**
     * 解析微信公众号模板。
     */
    private ChannelMessageSendRequest resolveWechatOfficialAccount(String templateKey,
                                                                   MessageSendRequest request,
                                                                   MessageChannelRequest channelRequest,
                                                                   MessageTemplateDefinition.WechatOfficialAccountTemplate template,
                                                                   String recipient) {
        Map<String, String> context = buildContext(request, channelRequest);
        ChannelMessageSendRequest resolved = base(channelRequest, templateKey, recipient, MessageChannel.WECHAT_OFFICIAL_ACCOUNT);
        resolved.setTemplateId(requireText(
            firstNonBlank(
                channelRequest.getAttributes().get("templateId"),
                runtimeConfig.getString(
                    templateProperty(templateKey, "wechat-official-account", "template-id"),
                    templateProperty(templateKey, "wechatOfficialAccount", "templateId")
                ),
                template.getTemplateId()
            ),
            "微信公众号模板 ID 不能为空"
        ));
        resolved.setUrl(renderOptional(firstNonBlank(
            channelRequest.getAttributes().get("url"),
            runtimeConfig.getString(
                templateProperty(templateKey, "wechat-official-account", "url"),
                templateProperty(templateKey, "wechatOfficialAccount", "url")
            ),
            template.getUrl()
        ), context));
        resolved.setMiniProgramAppId(renderOptional(firstNonBlank(
            channelRequest.getAttributes().get("miniProgramAppId"),
            runtimeConfig.getString(
                templateProperty(templateKey, "wechat-official-account", "mini-program-app-id"),
                templateProperty(templateKey, "wechatOfficialAccount", "miniProgramAppId")
            ),
            template.getMiniProgramAppId()
        ), context));
        resolved.setMiniProgramPagePath(renderOptional(firstNonBlank(
            channelRequest.getAttributes().get("miniProgramPagePath"),
            runtimeConfig.getString(
                templateProperty(templateKey, "wechat-official-account", "mini-program-page-path"),
                templateProperty(templateKey, "wechatOfficialAccount", "miniProgramPagePath")
            ),
            template.getMiniProgramPagePath()
        ), context));
        resolved.setData(resolveData(
            template.getData(),
            resolveRuntimeMap(
                templateProperty(templateKey, "wechat-official-account", "data."),
                templateProperty(templateKey, "wechatOfficialAccount", "data.")
            ),
            channelRequest.getAttributes(),
            context
        ));
        return resolved;
    }

    /**
     * 解析微信小程序模板。
     */
    private ChannelMessageSendRequest resolveWechatMiniProgram(String templateKey,
                                                               MessageSendRequest request,
                                                               MessageChannelRequest channelRequest,
                                                               MessageTemplateDefinition.WechatMiniProgramTemplate template,
                                                               String recipient) {
        String templateId = templateProperty(templateKey, "template-id");
        String data = templateProperty(templateKey, "data");
        String page = templateProperty(templateKey, "page");
        template.setTemplateId(templateId);
        template.setData(JSONObject.parseObject(data, Map.class));
        template.setPage(page);
        Map<String, String> context = buildContext(request, channelRequest);
        ChannelMessageSendRequest resolved = base(channelRequest, templateKey, recipient, MessageChannel.WECHAT_MINI_PROGRAM);
        resolved.setTemplateId(requireText(
            firstNonBlank(
                channelRequest.getAttributes().get("templateId"),
                runtimeConfig.getString(
                    templateProperty(templateKey, "wechat-mini-program", "template-id"),
                    templateProperty(templateKey, "wechatMiniProgram", "templateId")
                ),
                template.getTemplateId()
            ),
            "微信小程序模板 ID 不能为空"
        ));
        resolved.setPage(renderOptional(firstNonBlank(
            channelRequest.getAttributes().get("page"),
            runtimeConfig.getString(
                templateProperty(templateKey, "wechat-mini-program", "page"),
                templateProperty(templateKey, "wechatMiniProgram", "page")
            ),
            template.getPage()
        ), context));
        resolved.setMiniprogramState(defaultIfBlank(firstNonBlank(
            channelRequest.getAttributes().get("miniprogramState"),
            runtimeConfig.getString(
                templateProperty(templateKey, "wechat-mini-program", "miniprogram-state"),
                templateProperty(templateKey, "wechatMiniProgram", "miniprogramState")
            ),
            template.getMiniprogramState()
        ), "formal"));
        resolved.setLang(defaultIfBlank(firstNonBlank(
            channelRequest.getAttributes().get("lang"),
            runtimeConfig.getString(
                templateProperty(templateKey, "wechat-mini-program", "lang"),
                templateProperty(templateKey, "wechatMiniProgram", "lang")
            ),
            template.getLang()
        ), "zh_CN"));
        resolved.setData(resolveData(
            template.getData(),
            resolveRuntimeMap(
                templateProperty(templateKey, "wechat-mini-program", "data."),
                templateProperty(templateKey, "wechatMiniProgram", "data.")
            ),
            channelRequest.getAttributes(),
            context
        ));
        return resolved;
    }

    /**
     * 解析邮件模板。
     */
    private ChannelMessageSendRequest resolveEmail(String templateKey,
                                                   MessageSendRequest request,
                                                   MessageChannelRequest channelRequest,
                                                   MessageTemplateDefinition.EmailTemplate template,
                                                   String recipient) {
        Map<String, String> context = buildContext(request, channelRequest);
        ChannelMessageSendRequest resolved = base(channelRequest, templateKey, recipient, MessageChannel.EMAIL);
        resolved.setSubject(requireText(renderOptional(firstNonBlank(
            channelRequest.getAttributes().get("subject"),
            runtimeConfig.getString(templateProperty(templateKey, "email", "subject")),
            template.getSubject()
        ), context), "邮件主题不能为空"));
        resolved.setContent(requireText(renderOptional(firstNonBlank(
            channelRequest.getAttributes().get("content"),
            runtimeConfig.getString(templateProperty(templateKey, "email", "content")),
            template.getContent()
        ), context), "邮件内容不能为空"));
        resolved.setHtml(Boolean.valueOf(defaultIfBlank(firstNonBlank(
            channelRequest.getAttributes().get("html"),
            runtimeConfig.getString(templateProperty(templateKey, "email", "html"))
        ), String.valueOf(template.isHtml()))));
        resolved.setFrom(renderOptional(firstNonBlank(
            channelRequest.getAttributes().get("from"),
            runtimeConfig.getString(templateProperty(templateKey, "email", "from")),
            template.getFrom()
        ), context));
        resolved.setReplyTo(renderOptional(firstNonBlank(
            channelRequest.getAttributes().get("replyTo"),
            runtimeConfig.getString(
                templateProperty(templateKey, "email", "reply-to"),
                templateProperty(templateKey, "email", "replyTo")
            ),
            template.getReplyTo()
        ), context));
        return resolved;
    }

    /**
     * 构建渠道发送请求的基础信息。
     */
    private ChannelMessageSendRequest base(MessageChannelRequest channelRequest,
                                           String templateKey,
                                           String recipient,
                                           MessageChannel channel) {
        ChannelMessageSendRequest resolved = new ChannelMessageSendRequest();
        resolved.setChannel(channel);
        resolved.setTemplateKey(templateKey);
        resolved.setRecipient(recipient);
        resolved.setProvider(channelRequest.getProvider());
        resolved.setAttributes(copy(channelRequest.getAttributes()));
        return resolved;
    }

    /**
     * 合并模板数据、运行时数据和请求数据。
     */
    private Map<String, String> resolveData(Map<String, String> templateData,
                                            Map<String, String> runtimeData,
                                            Map<String, String> attributes,
                                            Map<String, String> context) {
        Map<String, String> data = new LinkedHashMap<String, String>();
        if (templateData != null) {
            data.putAll(renderMap(templateData, context));
        }
        data.putAll(renderMap(runtimeData, context));
        data.putAll(renderMap(extractPrefixed(attributes, "data."), context));
        return data;
    }

    /**
     * 判断模板是否存在。
     * 模板存在性完全依赖运行时配置前缀，避免再次回退到配置文件中的模板定义。
     */
    private MessageTemplateDefinition.Template resolveTemplate(String templateKey) {
        return runtimeConfig.hasPrefix("app.message.templates." + templateKey + ".")
            ? new MessageTemplateDefinition.Template()
            : null;
    }

    /**
     * 构建占位符渲染上下文。
     */
    private Map<String, String> buildContext(MessageSendRequest request, MessageChannelRequest channelRequest) {
        Map<String, String> context = new LinkedHashMap<String, String>();
        if (request.getParams() != null) {
            context.putAll(request.getParams());
        }
        if (channelRequest.getAttributes() != null) {
            context.putAll(channelRequest.getAttributes());
        }
        context.put("recipient", defaultIfBlank(channelRequest.getRecipient(), ""));
        context.put("provider", defaultIfBlank(channelRequest.getProvider(), ""));
        return context;
    }

    /**
     * 提取指定前缀的请求属性。
     */
    private Map<String, String> extractPrefixed(Map<String, String> attributes, String prefix) {
        Map<String, String> values = new LinkedHashMap<String, String>();
        if (attributes == null || attributes.isEmpty()) {
            return values;
        }
        for (Map.Entry<String, String> entry : attributes.entrySet()) {
            if (!StringUtils.hasText(entry.getKey()) || !entry.getKey().startsWith(prefix)) {
                continue;
            }
            values.put(entry.getKey().substring(prefix.length()), entry.getValue());
        }
        return values;
    }

    /**
     * 按前缀收集运行时配置中的 Map 型模板字段。
     */
    private Map<String, String> resolveRuntimeMap(String... prefixes) {
        Map<String, String> values = new LinkedHashMap<String, String>();
        if (prefixes == null) {
            return values;
        }
        for (String prefix : prefixes) {
            if (!StringUtils.hasText(prefix)) {
                continue;
            }
            for (Map.Entry<String, String> entry : runtimeConfig.getByPrefix(prefix).entrySet()) {
                String key = entry.getKey().substring(prefix.length());
                if (!StringUtils.hasText(key) || values.containsKey(key)) {
                    continue;
                }
                values.put(key, entry.getValue());
            }
        }
        return values;
    }

    /**
     * 渲染 Map 中的占位符值。
     */
    private Map<String, String> renderMap(Map<String, String> source, Map<String, String> context) {
        Map<String, String> rendered = new LinkedHashMap<String, String>();
        if (source == null) {
            return rendered;
        }
        for (Map.Entry<String, String> entry : source.entrySet()) {
            if (!StringUtils.hasText(entry.getKey())) {
                continue;
            }
            rendered.put(entry.getKey(), render(entry.getValue(), context));
        }
        return rendered;
    }

    /**
     * 复制请求属性，避免修改原始对象。
     */
    private Map<String, String> copy(Map<String, String> source) {
        Map<String, String> target = new LinkedHashMap<String, String>();
        if (source != null) {
            target.putAll(source);
        }
        return target;
    }

    /**
     * 仅在模板值非空时渲染占位符。
     */
    private String renderOptional(String template, Map<String, String> context) {
        if (!StringUtils.hasText(template)) {
            return template;
        }
        return render(template, context);
    }

    /**
     * 渲染占位符模板。
     */
    private String render(String template, Map<String, String> context) {
        if (template == null) {
            return null;
        }
        String rendered = template;
        for (Map.Entry<String, String> entry : context.entrySet()) {
            rendered = rendered.replace("${" + entry.getKey() + "}", defaultIfBlank(entry.getValue(), ""));
        }
        return rendered;
    }

    /**
     * 提取模板内容中的占位符键。
     */
    private Set<String> extractTemplatePlaceholders(String template) {
        Set<String> placeholders = new LinkedHashSet<String>();
        if (!StringUtils.hasText(template)) {
            return placeholders;
        }
        int start = 0;
        while (start < template.length()) {
            int open = template.indexOf("${", start);
            if (open < 0) {
                break;
            }
            int close = template.indexOf('}', open + 2);
            if (close < 0) {
                break;
            }
            String key = template.substring(open + 2, close).trim();
            if (StringUtils.hasText(key)) {
                placeholders.add(key);
            }
            start = close + 1;
        }
        return placeholders;
    }

    /**
     * 按短信内容模板中的占位符补齐模板参数。
     */
    private void mergeContentTemplateParams(Map<String, String> templateParams,
                                            Set<String> placeholders,
                                            Map<String, String> context) {
        for (String placeholder : placeholders) {
            if (templateParams.containsKey(placeholder)) {
                continue;
            }
            templateParams.put(placeholder, renderOptional(context.get(placeholder), context));
        }
    }

    /**
     * 生成模板字段的标准运行时配置键。
     */
    private String templateProperty(String templateKey, String channel, String field) {
        return "app.message.templates." + templateKey + "." + channel + "." + field;
    }

    /**
     * 生成短信通道平台级配置键。
     */
    private String smsProperty(String field) {
        return "app.message.sms." + field;
    }

    /**
     * 生成短信供应商级配置键。
     */
    private String smsProviderProperty(String provider, String field) {
        return smsProperty(provider + "." + field);
    }

    /**
     * 解析短信签名。
     * 优先使用请求显式值，其次使用供应商级运行时配置，最后兼容历史模板级运行时配置。
     */
    private String resolveSmsSignName(String provider,
                                      String templateKey,
                                      MessageChannelRequest channelRequest,
                                      MessageTemplateDefinition.SmsTemplate template) {
        String normalizedProvider = defaultIfBlank(provider, runtimeConfig.getString(smsProperty("provider")));
        String providerSignName = null;
        if (StringUtils.hasText(normalizedProvider)) {
            String providerCode = normalizedProvider.trim();
            providerSignName = runtimeConfig.getString(
                smsProviderProperty(providerCode, "sign-name"),
                smsProviderProperty(providerCode, "signName")
            );
        }
        return firstNonBlank(
            channelRequest.getAttributes().get("signName"),
            providerSignName,
            runtimeConfig.getString(
                templateProperty(templateKey, "sms", "sign-name"),
                templateProperty(templateKey, "sms", "signName")
            ),
            template.getSignName()
        );
    }

    /**
     * 校验并返回非空字符串。
     */
    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BizException(message);
        }
        return value.trim();
    }

    /**
     * 为空时返回默认值。
     */
    private String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }

    /**
     * 返回第一个非空字符串。
     */
    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String templateProperty(String templateKey, String field) {
        return runtimeConfig.getString("app.message.templates." + templateKey + "." + field);
    }
}