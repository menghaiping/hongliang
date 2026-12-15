package com.yoao.boot.common;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CommonMessageResolver {

    private final MessageSource messageSource;

    public CommonMessageResolver(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String message(String code) {
        return message(code, code);
    }

    public String message(String code, String defaultMessage, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(code, args, defaultMessage, locale);
    }
}
