package com.centerser.backend.aspect;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadPoolExecutor;

import com.centerser.backend.utils.IPUtil;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.alibaba.fastjson.JSON;
import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.constant.SaSessionConstant;
import com.centerser.backend.entity.operation_log.OperationLogEntity;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.service.OperationLogService;

import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * 操作日志切面
 * 
 * @author rbw
 * @date 2026-01-30
 * @version 1.0.0
 * @since 1.0.0
 */
@Aspect
@Component
@Slf4j
public class OperationLogAspect {

    private final OperationLogService logService;

    private final ThreadPoolExecutor logThreadPool;

    public OperationLogAspect(OperationLogService logService, ThreadPoolExecutor logThreadPool) {
        this.logService = logService;
        this.logThreadPool = logThreadPool;
    }

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLogAnnotation operationLog) throws Throwable {
        Object result = null;
        long startTime = System.currentTimeMillis();

        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        OperationLogEntity entity = new OperationLogEntity();
        entity.setModule(operationLog.module());
        entity.setType(operationLog.type());
        entity.setDescription(operationLog.description());
        entity.setRequestUri(request.getRequestURI());
        entity.setMethod(request.getMethod());
        entity.setIp(IPUtil.getClientIp(request));
        entity.setUserAgent(request.getHeader("User-Agent"));
        entity.setCreateTime(LocalDateTime.now());

        // 获取当前用户（根据你的认证体系调整）
        User user = null;
        try {
            user = (User) StpUtil.getSession().get(SaSessionConstant.CURRENT_USER);
        } catch (Exception e) {
            
        }
        if (user != null) {
            entity.setUsername(user.getUsername());
            entity.setUserId(user.getId());
        }

        // 记录参数（敏感字段需脱敏）
        if (operationLog.saveParam()) {
            Object[] args = joinPoint.getArgs();
            String params = JSON.toJSONString(filterSensitiveData(args));
            entity.setParams(params);
        }

        
        try {
            result = joinPoint.proceed();
            entity.setStatus(1);
            if (operationLog.saveResult()) {
                entity.setResult(JSON.toJSONString(result));
            }
        } catch (Exception e) {
            entity.setStatus(0);
            entity.setErrorMsg(StringUtils.substring(e.getMessage(), 0, 500));
            throw e;
        } finally {
            entity.setDuration(System.currentTimeMillis() - startTime);
            // 异步保存（不影响主业务性能）
            asyncSaveLog(entity);
        }

        return result;
    }

    private void asyncSaveLog(OperationLogEntity entity) {
        logThreadPool.execute(() -> {
            try {
                logService.save(entity);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        });
    }

    // 敏感数据过滤（如密码、手机号等）
    private Object filterSensitiveData(Object[] args) {
        // 实现复制对象并脱敏敏感字段
        // 此处省略具体实现
        return args;
    }
}
