package com.chenmingbiu.shop.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * AOP 日志切面：环绕通知（@Around）拦截 service 包下所有方法，
 * 统一记录调用耗时与异常，业务代码无须关心日志。
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    /** 环绕通知：记录 service 方法耗时，异常时记录并原样抛出 */
    @Around("execution(* com.chenmingbiu.shop.service..*.*(..))")
    public Object logServiceCall(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        String target = pjp.getSignature().getDeclaringType().getSimpleName()
                + "." + pjp.getSignature().getName();
        try {
            Object result = pjp.proceed();
            log.info("[AOP] {} 执行完成，耗时 {} ms", target, elapsedMillis(start));
            return result;
        } catch (Throwable ex) {
            log.warn("[AOP] {} 抛出异常 {}: {}，耗时 {} ms",
                    target, ex.getClass().getSimpleName(), ex.getMessage(), elapsedMillis(start));
            throw ex;
        }
    }

    /** 将纳秒计时起点换算成已耗毫秒数 */
    private static long elapsedMillis(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
