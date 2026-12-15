package com.yoao.boot.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * ID价值校验器。
 */
public class IdValueValidator implements ConstraintValidator<IdValue, Long> {

    /**
     * 处理valid。
     */
    @Override
    public boolean isValid(Long value, ConstraintValidatorContext context) {
        return value == null || value.longValue() > 0L;
    }
}
