package com.yoao.boot.permission.aspect;

import com.yoao.boot.permission.annotation.DataPermission;
import com.yoao.boot.permission.annotation.DataPermissionIgnore;
import com.yoao.boot.permission.config.DataPermissionProperties;
import com.yoao.boot.permission.context.DataPermissionContext;
import com.yoao.boot.permission.model.DataPermissionRule;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.AnnotatedElementUtils;

@Aspect
public class DataPermissionAspect {

    private final DataPermissionProperties properties;

    public DataPermissionAspect(DataPermissionProperties properties) {
        this.properties = properties;
    }

    @Around("@annotation(com.yoao.boot.permission.annotation.DataPermission) || " +
        "@annotation(com.yoao.boot.permission.annotation.DataPermissions) || " +
        "@within(com.yoao.boot.permission.annotation.DataPermission) || " +
        "@within(com.yoao.boot.permission.annotation.DataPermissions)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        if (!properties.isEnabled()) {
            return joinPoint.proceed();
        }
        Method interfaceMethod = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Class<?> targetClass = joinPoint.getTarget() == null ? interfaceMethod.getDeclaringClass() : joinPoint.getTarget().getClass();
        Method method = AopUtils.getMostSpecificMethod(interfaceMethod, targetClass);
        if (isIgnored(interfaceMethod, method, targetClass)) {
            return joinPoint.proceed();
        }
        List<DataPermissionRule> rules = resolveRules(interfaceMethod, method, targetClass);
        if (rules.isEmpty()) {
            return joinPoint.proceed();
        }
        DataPermissionContext.push(rules);
        try {
            return joinPoint.proceed();
        } finally {
            DataPermissionContext.pop();
        }
    }

    private boolean isIgnored(Method interfaceMethod, Method method, Class<?> targetClass) {
        return AnnotatedElementUtils.hasAnnotation(targetClass, DataPermissionIgnore.class)
            || AnnotatedElementUtils.hasAnnotation(interfaceMethod, DataPermissionIgnore.class)
            || AnnotatedElementUtils.hasAnnotation(method, DataPermissionIgnore.class);
    }

    private List<DataPermissionRule> resolveRules(Method interfaceMethod, Method method, Class<?> targetClass) {
        List<DataPermissionRule> rules = new ArrayList<DataPermissionRule>();
        addRules(rules, AnnotatedElementUtils.findMergedRepeatableAnnotations(targetClass, DataPermission.class));
        addRules(rules, AnnotatedElementUtils.findMergedRepeatableAnnotations(interfaceMethod, DataPermission.class));
        if (!method.equals(interfaceMethod)) {
            addRules(rules, AnnotatedElementUtils.findMergedRepeatableAnnotations(method, DataPermission.class));
        }
        return rules.isEmpty() ? Collections.<DataPermissionRule>emptyList() : rules;
    }

    private void addRule(List<DataPermissionRule> rules, DataPermissionRule rule) {
        if (!rules.contains(rule)) {
            rules.add(rule);
        }
    }

    private void addRules(List<DataPermissionRule> rules, Iterable<DataPermission> annotations) {
        if (annotations == null) {
            return;
        }
        for (DataPermission annotation : annotations) {
            addRule(rules, DataPermissionRule.from(annotation));
        }
    }
}