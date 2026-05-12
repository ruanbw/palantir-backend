package com.centerser.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 请求日志拦截器
 * 记录请求路径、方法、参数和请求体
 */
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);

    private static final int MAX_BODY_LENGTH = 2048;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                            @NonNull HttpServletResponse response,
                            @NonNull Object handler) {
        // 在 request attribute 中保存基本信息，afterCompletion 中使用
        request.setAttribute("_requestStartTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                @NonNull HttpServletResponse response,
                                @NonNull Object handler, Exception ex) {
        try {
            String method = request.getMethod();
            String uri = request.getRequestURI();
            String queryString = request.getQueryString();

            String fullPath = uri;
            if (queryString != null && !queryString.isEmpty()) {
                fullPath += "?" + queryString;
            }

            String parameters = getRequestParameters(request);
            String body = getRequestBody(request);

            // 计算耗时
            Long startTime = (Long) request.getAttribute("_requestStartTime");
            long duration = startTime != null ? System.currentTimeMillis() - startTime : -1;

            log.info("[请求日志] Method: {}, URI: {}, Parameters: {}, Body: {}, 耗时: {}ms",
                    method, fullPath, parameters, body, duration);

        } catch (Exception e) {
            log.warn("记录请求日志时发生错误", e);
        }
    }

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

    private String getRequestBody(HttpServletRequest request) {
        String method = request.getMethod();
        if (!"POST".equals(method) && !"PUT".equals(method) && !"PATCH".equals(method)) {
            return "";
        }

        String contentType = request.getContentType();
        if (contentType == null ||
            (!contentType.contains("application/json") &&
             !contentType.contains("application/x-www-form-urlencoded") &&
             !contentType.contains("multipart/form-data"))) {
            return "";
        }

        if (contentType.contains("multipart/form-data")) {
            return "[文件上传请求]";
        }

        if (request instanceof ContentCachingRequestWrapper wrappedRequest) {
            byte[] content = getCachedOrUnreadBody(wrappedRequest);

            if (content.length > 0) {
                String body = new String(content, getRequestCharset(wrappedRequest));

                if (body.length() > MAX_BODY_LENGTH) {
                    return body.substring(0, MAX_BODY_LENGTH) + "... [已截断]";
                }

                return body;
            }
        }

        return "[请求体未被读取]";
    }

    private byte[] getCachedOrUnreadBody(ContentCachingRequestWrapper request) {
        byte[] content = request.getContentAsByteArray();
        if (content.length > 0) {
            return content;
        }

        try {
            byte[] unreadContent = request.getInputStream().readAllBytes();
            byte[] cachedContent = request.getContentAsByteArray();
            return cachedContent.length > 0 ? cachedContent : unreadContent;
        } catch (IOException | IllegalStateException e) {
            log.warn("读取请求体时发生错误", e);
            return new byte[0];
        }
    }

    private Charset getRequestCharset(HttpServletRequest request) {
        String encoding = request.getCharacterEncoding();
        if (encoding == null || encoding.isBlank()) {
            return StandardCharsets.UTF_8;
        }

        try {
            return Charset.forName(encoding);
        } catch (Exception e) {
            return StandardCharsets.UTF_8;
        }
    }
}
