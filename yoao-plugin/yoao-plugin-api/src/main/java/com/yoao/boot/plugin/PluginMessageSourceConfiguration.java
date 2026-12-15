package com.yoao.boot.plugin;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

@Configuration
public class PluginMessageSourceConfiguration {

    @Bean(name = AbstractApplicationContext.MESSAGE_SOURCE_BEAN_NAME)
    @ConditionalOnMissingBean(name = AbstractApplicationContext.MESSAGE_SOURCE_BEAN_NAME)
    public MessageSource messageSource(Environment environment) {
        PluginAwareMessageSource messageSource = new PluginAwareMessageSource(
            resolveBasenames(environment),
            resolveEncoding(environment)
        );
        messageSource.setUseCodeAsDefaultMessage(environment.getProperty(
            "spring.messages.use-code-as-default-message",
            Boolean.class,
            false
        ));
        messageSource.setAlwaysUseMessageFormat(environment.getProperty(
            "spring.messages.always-use-message-format",
            Boolean.class,
            false
        ));
        return messageSource;
    }

    private List<String> resolveBasenames(Environment environment) {
        String basenameConfig = environment.getProperty("spring.messages.basename", "messages");
        List<String> basenames = new ArrayList<String>();
        String[] values = basenameConfig.split(",");
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                basenames.add(value.trim());
            }
        }
        if (basenames.isEmpty()) {
            basenames.add("messages");
        }
        return basenames;
    }

    private Charset resolveEncoding(Environment environment) {
        String encoding = environment.getProperty("spring.messages.encoding", "UTF-8");
        if (!StringUtils.hasText(encoding)) {
            return StandardCharsets.UTF_8;
        }
        return Charset.forName(encoding.trim());
    }
}
