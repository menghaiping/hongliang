package com.yoao.boot.validation;

import java.util.List;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * IDlist价值校验器。
 */
public class IdListValueValidator implements ConstraintValidator<IdListValue, List<Long>> {

    /**
     * 处理valid。
     */
    @Override
    public boolean isValid(List<Long> value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        for (Long item : value) {
            if (item == null || item.longValue() <= 0L) {
                return false;
            }
        }
        return true;
    }
}
