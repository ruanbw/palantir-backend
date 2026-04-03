package com.centerser.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 请求日志拦截器
 * 记录请求路径、方法、参数和请求体
 */
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);
    
    // 限制请求体最大长度，避免记录过大的请求
    private static final int MAX_BODY_LENGTH = 2048;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, 
                            @NonNull HttpServletResponse response, 
                            @NonNull Object handler) {
        
        try {
            String method = request.getMethod();
            String uri = request.getRequestURI();
            String queryString = request.getQueryString();
            
            // 构建完整的请求路径
            String fullPath = uri;
            if (queryString != null && !queryString.isEmpty()) {
                fullPath += "?" + queryString;
            }
            
            // 获取请求参数
            String parameters = getRequestParameters(request);
            
            // 获取请求体
            String body = getRequestBody(request);
            
            // 记录日志
            log.info("[请求日志] Method: {}, URI: {}, Parameters: {}, Body: {}", 
                    method, fullPath, parameters, body);
            
        } catch (Exception e) {
            // 记录日志时出错不应该影响请求处理
            log.warn("记录请求日志时发生错误", e);
        }
        
        return true;
    }
    
    /**
     * 获取请求参数
     */
    private String getRequestParameters(HttpServletRequest request) {
        Map<String, String[]> parameterMap = request.getParameterMap();
        if (parameterMap.isEmpty()) {
            return "{}";
        }
        
        return parameterMap.entrySet().stream()
                .map(entry -> {
                    String key = entry.getKey();
                    String[] values = entry.getValue();
                    String valueStr = values.length == 1 ? values[0] : String.join(",", values);
                    return key + "=" + valueStr;
                })
                .collect(Collectors.joining(", ", "{", "}"));
    }
    
    /**
     * 获取请求体
     */
    private String getRequestBody(HttpServletRequest request) {
        // 只处理有请求体的方法
        String method = request.getMethod();
        if (!"POST".equals(method) && !"PUT".equals(method) && !"PATCH".equals(method)) {
            return "";
        }
        
        // 只处理 JSON 或表单数据
        String contentType = request.getContentType();
        if (contentType == null || 
            (!contentType.contains("application/json") && 
             !contentType.contains("application/x-www-form-urlencoded") &&
             !contentType.contains("multipart/form-data"))) {
            return "";
        }
        
        // 如果是文件上传，不记录请求体
        if (contentType != null && contentType.contains("multipart/form-data")) {
            return "[文件上传请求]";
        }
        
        // 从 ContentCachingRequestWrapper 读取请求体
        if (request instanceof ContentCachingRequestWrapper) {
            ContentCachingRequestWrapper wrappedRequest = (ContentCachingRequestWrapper) request;
            byte[] contentAsByteArray = wrappedRequest.getContentAsByteArray();
            
            if (contentAsByteArray.length > 0) {
                String body = new String(contentAsByteArray, StandardCharsets.UTF_8);
                
                // 限制请求体长度
                if (body.length() > MAX_BODY_LENGTH) {
                    return body.substring(0, MAX_BODY_LENGTH) + "... [已截断]";
                }
                
                return body;
            }
        }
        
        return "";
    }
}
