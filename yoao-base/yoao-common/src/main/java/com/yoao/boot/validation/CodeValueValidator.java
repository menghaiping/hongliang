package com.yoao.boot.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 编码价值校验器。
 */
public class CodeValueValidator implements ConstraintValidator<CodeValue, String> {

    private static final String CODE_PATTERN = "^[0-9A-Za-z._:-]{1,64}$";

    /**
     * 处理valid。
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return isValidCode(value);
    }

    static boolean isValidCode(String value) {
        return value == null || value.trim().isEmpty() || value.matches(CODE_PATTERN);
    }
}
