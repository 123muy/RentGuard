package com.rentguard.aspect;

import com.rentguard.annotation.OperationLog;
import com.rentguard.entity.OperationLogEntity;
import com.rentguard.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 操作日志切面
 * 拦截@OperationLog注解的方法，自动记录操作日志
 *
 * 修复：实体类 OperationLog -> OperationLogEntity
 */
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    private final OperationLogMapper operationLogMapper;

    public OperationLogAspect(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    /**
     * 环绕通知：拦截带@OperationLog注解的方法
     */
    @Around("@annotation(com.rentguard.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录开始时间
        long startTime = System.currentTimeMillis();

        // 获取方法上的@OperationLog注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog operationLogAnnotation = method.getAnnotation(OperationLog.class);

        // 执行目标方法
        Object result;
        try {
            result = joinPoint.proceed();
            // 成功：记录操作日志
            saveOperationLog(operationLogAnnotation, joinPoint, startTime, 1, null);
        } catch (Throwable e) {
            // 失败：记录异常日志
            saveOperationLog(operationLogAnnotation, joinPoint, startTime, 0, e.getMessage());
            throw e;
        }

        return result;
    }

    /**
     * 保存操作日志到数据库
     */
    private void saveOperationLog(OperationLog annotation, ProceedingJoinPoint joinPoint,
                                   long startTime, int status, String errorMsg) {
        try {
            OperationLogEntity entity = new OperationLogEntity();

            // 操作描述
            entity.setOperation(annotation.value());

            // 请求方法名
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            entity.setMethod(signature.getDeclaringTypeName() + "." + signature.getName());

            // 请求参数
            if (annotation.saveParams()) {
                entity.setParams(Arrays.toString(joinPoint.getArgs()));
            }

            // 请求URL
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                entity.setUrl(request.getRequestURI());
                entity.setIp(getClientIp(request));
            }

            // 操作人
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof Long) {
                entity.setUserId((Long) authentication.getPrincipal());
            }

            // 执行耗时（毫秒）
            entity.setDuration(System.currentTimeMillis() - startTime);

            // 状态：1-成功，0-失败
            entity.setStatus(status);

            // 异常信息
            entity.setErrorMsg(errorMsg);

            entity.setCreateTime(LocalDateTime.now());
            operationLogMapper.insert(entity);

        } catch (Exception e) {
            log.error("保存操作日志失败：{}", e.getMessage(), e);
        }
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}