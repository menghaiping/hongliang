package com.yoao.boot.validation;

import java.util.List;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 编码list价值校验器。
 */
public class CodeListValueValidator implements ConstraintValidator<CodeListValue, List<String>> {

    /**
     * 处理valid。
     */
    @Override
    public boolean isValid(List<String> value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        for (String item : value) {
            if (!CodeValueValidator.isValidCode(item)) {
                return false;
            }
        }
        return true;
    }
}
