package com.campus.logistics.aspect;

import com.campus.logistics.security.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class LogAspect {

    @Pointcut("execution(* com.campus.logistics.service.*.*(..)) && " +
              "(@annotation(org.springframework.transaction.annotation.Transactional) || " +
              "execution(* com.campus.logistics.service.*.create*(..)) || " +
              "execution(* com.campus.logistics.service.*.update*(..)) || " +
              "execution(* com.campus.logistics.service.*.delete*(..)) || " +
              "execution(* com.campus.logistics.service.*.save*(..)) || " +
              "execution(* com.campus.logistics.service.*.remove*(..)))")
    public void businessPointcut() {}

    @Around("businessPointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        String username = "anonymous";
        try {
            username = SecurityUtils.getCurrentUsername();
        } catch (Exception ignored) {}

        log.info("[{}] 用户 {} 调用 {}.{}, 参数: {}", 
                getOperationType(methodName), username, className, methodName, 
                Arrays.toString(args));

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            log.info("[{}] {}.{} 执行成功, 耗时: {}ms", 
                    getOperationType(methodName), className, methodName, duration);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("[{}] {}.{} 执行失败, 耗时: {}ms, 错误: {}", 
                    getOperationType(methodName), className, methodName, duration, e.getMessage());
            throw e;
        }
    }

    private String getOperationType(String methodName) {
        if (methodName.startsWith("create") || methodName.startsWith("save") || methodName.startsWith("add")) {
            return "新增";
        } else if (methodName.startsWith("update") || methodName.startsWith("modify")) {
            return "修改";
        } else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            return "删除";
        }
        return "操作";
    }
}
