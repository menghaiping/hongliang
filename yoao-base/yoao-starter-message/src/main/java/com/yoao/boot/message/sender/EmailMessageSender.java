package com.yoao.boot.message.sender;

import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.service.MessageRuntimeConfig;
import java.util.function.Supplier;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 邮件消息发送器。
 * 邮件通道业务配置统一从运行时热刷新配置读取，不再回退到配置文件。
 */
@Component
public class EmailMessageSender implements MessageSender {

    /**
     * 默认邮件通道开关。
     */
    private static final boolean DEFAULT_EMAIL_ENABLED = true;

    /**
     * 消息运行时配置读取器。
     */
    private final MessageRuntimeConfig runtimeConfig;

    /**
     * JavaMail 发送器。
     */
    private final Supplier<JavaMailSender> javaMailSenderSupplier;

    @Autowired
    public EmailMessageSender(MessageRuntimeConfig runtimeConfig,
                              ObjectProvider<JavaMailSender> javaMailSenderProvider) {
        this(runtimeConfig, javaMailSenderProvider::getIfAvailable);
    }

    /**
     * 兼容直接构造发送器的调用方。
     */
    public EmailMessageSender(MessageRuntimeConfig runtimeConfig,
                              JavaMailSender javaMailSender) {
        this(runtimeConfig, () -> javaMailSender);
    }

    private EmailMessageSender(MessageRuntimeConfig runtimeConfig,
                               Supplier<JavaMailSender> javaMailSenderSupplier) {
        this.runtimeConfig = runtimeConfig;
        this.javaMailSenderSupplier = javaMailSenderSupplier;
    }

    @Override
    public MessageChannel channel() {
        return MessageChannel.EMAIL;
    }

    @Override
    public void send(ChannelMessageSendRequest request) {
        if (!resolveEnabled()) {
            throw new BizException("邮件通道未开启");
        }
        try {
            if (request == null) {
                throw new BizException("邮件发送请求不能为空");
            }
            JavaMailSender javaMailSender = javaMailSenderSupplier.get();
            if (javaMailSender == null) {
                throw new BizException("当前未配置邮件发送能力，请检查 spring.mail 配置");
            }
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setTo(requireText(request.getRecipient(), "邮件接收人不能为空"));
            helper.setSubject(requireText(request.getSubject(), "邮件主题不能为空"));
            helper.setText(requireText(request.getContent(), "邮件内容不能为空"), request.getHtml() == null || request.getHtml().booleanValue());
            String from = firstNonBlank(request.getFrom(), resolveFrom());
            if (StringUtils.hasText(from)) {
                helper.setFrom(from.trim());
            }
            String replyTo = firstNonBlank(request.getReplyTo(), resolveReplyTo());
            if (StringUtils.hasText(replyTo)) {
                helper.setReplyTo(replyTo.trim());
            }
            javaMailSender.send(mimeMessage);
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException("邮件发送失败：" + ex.getMessage());
        }
    }

    /**
     * 解析邮件通道开关。
     */
    private boolean resolveEnabled() {
        Boolean enabled = runtimeConfig.getBoolean("app.message.email.enabled");
        return enabled != null ? enabled.booleanValue() : DEFAULT_EMAIL_ENABLED;
    }

    /**
     * 解析默认发件人。
     */
    private String resolveFrom() {
        return runtimeConfig.getString("app.message.email.from");
    }

    /**
     * 解析默认回复地址。
     */
    private String resolveReplyTo() {
        return runtimeConfig.getString("app.message.email.reply-to", "app.message.email.replyTo");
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
}
