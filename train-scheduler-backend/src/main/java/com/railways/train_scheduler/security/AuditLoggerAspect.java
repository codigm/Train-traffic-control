package com.railways.train_scheduler.security;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
public class AuditLoggerAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditLoggerAspect.class);

    @AfterReturning("@annotation(AuditLog)")
    public void logAuditActivity(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        AuditLog auditLog = method.getAnnotation(AuditLog.class);
        
        String action = auditLog.action().isEmpty() ? method.getName() : auditLog.action();
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = (authentication != null && authentication.isAuthenticated()) 
                            ? authentication.getName() 
                            : "System/Anonymous";
        
        log.warn("AUDIT LOG | User: [{}] | Action: [{}] | Method: [{}] | Timestamp: [{}]", 
                 username, action, signature.toShortString(), LocalDateTime.now());
    }
}
