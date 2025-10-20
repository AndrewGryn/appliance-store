package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingAspect {


    @Before("@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)")
    public void logBefore(JoinPoint joinPoint) {
        log.info("▶️ Виклик методу: {}", joinPoint.getSignature().toShortString());
    }


    @AfterReturning(
            pointcut = "@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)",
            returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("✅ Метод успішно завершився: {} | Результат = {}",
                joinPoint.getSignature().toShortString(), result);
    }


    @AfterThrowing(
            pointcut = "@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)",
            throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        log.error("❌ Помилка в методі: {} | Причина: {}",
                joinPoint.getSignature().toShortString(), ex.getMessage());
    }

    @Around("@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result;
        try {
            result = joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - start;
            log.info("⏱ Метод {} виконувався {} мс", joinPoint.getSignature().toShortString(), duration);
        }
        return result;
    }
}