package com.yoao.boot.message.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.message.sender.AliyunSmsProviderSender;
import com.yoao.boot.message.sender.SmsProviderSender;
import com.yoao.boot.message.sender.VolcengineSmsProviderSender;
import com.yoao.boot.message.service.MessageRuntimeConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 消息模块基础配置。
 */
@Configuration
public class MessageConfig {

    /**
     * 构建 RestTemplate 实例。
     */
    @Bean
    public RestTemplate messageRestTemplate() {
        return new RestTemplate();
    }

    /**
     * 按运行时 classpath 显式注册阿里云短信发送器，避免不同主服务之间的装配差异。
     */
    @Configuration
    @ConditionalOnClass(name = {
        "com.aliyuncs.exceptions.ClientException",
        "com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest"
    })
    static class AliyunSmsProviderConfiguration {

        @Bean(name = "aliyunSmsProviderSender")
        @ConditionalOnMissingBean(name = "aliyunSmsProviderSender")
        public SmsProviderSender aliyunSmsProviderSender(ObjectMapper objectMapper,
                                                         MessageRuntimeConfig runtimeConfig) {
            return new AliyunSmsProviderSender(objectMapper, runtimeConfig);
        }
    }

    /**
     * 按运行时 classpath 显式注册火山短信发送器，避免缺少 SDK 的主服务启动失败。
     */
    @Configuration
    @ConditionalOnClass(name = {
            "com.volcengine.model.request.SmsSendRequest",
            "com.volcengine.service.sms.SmsService"
    })
    static class VolcengineSmsProviderConfiguration {

        @Bean(name = "volcengineSmsProviderSender")
        @ConditionalOnMissingBean(name = "volcengineSmsProviderSender")
        public SmsProviderSender volcengineSmsProviderSender(MessageRuntimeConfig runtimeConfig) {
            return new VolcengineSmsProviderSender(runtimeConfig);
        }
    }
}
