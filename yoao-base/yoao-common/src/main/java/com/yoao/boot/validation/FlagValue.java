package com.yoao.boot.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FlagValueValidator.class)
public @interface FlagValue {

    String message() default "{validation.flag.invalid}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
