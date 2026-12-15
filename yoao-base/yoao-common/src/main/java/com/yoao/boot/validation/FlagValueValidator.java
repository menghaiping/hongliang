package com.yoao.boot.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 标记价值校验器。
 */
public class FlagValueValidator implements ConstraintValidator<FlagValue, Integer> {

    /**
     * 处理valid。
     */
    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        return value == null || value == 0 || value == 1;
    }
}
