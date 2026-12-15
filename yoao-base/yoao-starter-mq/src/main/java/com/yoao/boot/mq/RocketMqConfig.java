package com.yoao.boot.mq;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RocketMQ 基础配置类。
 */
@Configuration
@ConditionalOnClass(RocketMQTemplate.class)
@AutoConfigureAfter(name = "org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration")
public class RocketMqConfig {

    /**
     * 在 RocketMQTemplate 可用时注册统一消息发布器。
     *
     * @param rocketMQTemplate RocketMQ 模板实例
     * @return 消息发布器
     */
    @Bean
    @ConditionalOnBean(RocketMQTemplate.class)
    @ConditionalOnMissingBean(MessagePublisher.class)
    public MessagePublisher messagePublisher(RocketMQTemplate rocketMQTemplate) {
        return new RocketMqMessageService(rocketMQTemplate);
    }
}
