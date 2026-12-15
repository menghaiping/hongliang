package com.yoao.boot.logging;

import com.yoao.boot.security.SecurityUser;
import com.yoao.boot.security.SecurityUtils;
import com.yoao.boot.mongo.MongoAuditService;
import com.yoao.boot.mongo.OperationAuditRecord;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * operationlogaspect组件。
 */
@Aspect
@Component
public class OperationLogAspect {

    private final MongoAuditService mongoAuditService;

    public OperationLogAspect(MongoAuditService mongoAuditService) {
        this.mongoAuditService = mongoAuditService;
    }

    /**
     * 处理returning。
     */
    @AfterReturning("@annotation(operationLog)")
    public void afterReturning(JoinPoint joinPoint, OperationLog operationLog) {
        OperationAuditRecord log = new OperationAuditRecord();
        try {
            SecurityUser currentUser = SecurityUtils.currentUser();
            log.setUserId(currentUser.getUser().getId());
            log.setUsername(currentUser.getUser().getUsername());
        } catch (Exception ex) {
            log.setUsername("anonymous");
        }
        log.setModule(operationLog.module());
        log.setAction(operationLog.action());
        log.setBusinessKey(joinPoint.getSignature().getName());
        log.setDetail(Arrays.stream(joinPoint.getArgs()).map(String::valueOf).collect(Collectors.joining(" | ")));
        log.setCreateTime(LocalDateTime.now());
        mongoAuditService.saveOperationLog(log);
    }
}
