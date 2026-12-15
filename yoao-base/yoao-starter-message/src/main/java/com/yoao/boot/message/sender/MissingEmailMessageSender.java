package com.yoao.boot.message.sender;

import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * 缺省邮件发送器。
 *
 * @deprecated 邮件能力由 {@link EmailMessageSender} 统一处理；未配置
 * {@link JavaMailSender} 时由其在发送阶段返回明确错误。
 */
@Deprecated
public class MissingEmailMessageSender implements MessageSender {

    /**
     * 返回支持的渠道。
     */
    @Override
    public MessageChannel channel() {
        return MessageChannel.EMAIL;
    }

    /**
     * 发送消息。
     */
    @Override
    public void send(ChannelMessageSendRequest request) {
        throw new BizException("当前未配置邮件发送能力，请检查 spring.mail 配置");
    }
}
