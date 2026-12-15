package com.yoao.boot.message.dispatch;

import com.yoao.boot.message.model.ChannelMessageSendRequest;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.sender.MessageSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 同步直连投递网关。
 */
@Component
@ConditionalOnMissingBean(MessageDispatchGateway.class)
public class DirectMessageDispatchGateway implements MessageDispatchGateway {

    /**
     * 投递消息。
     */
    @Override
    public void dispatch(MessageChannel channel, ChannelMessageSendRequest request, MessageSender sender) {
        sender.send(request);
    }
}
