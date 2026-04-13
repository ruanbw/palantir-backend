package com.centerser.backend.controller;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.util.SaResult;
import org.mybatis.spring.MyBatisSystemException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

/**
 * 全局异常处理器
 * 
 * @author rbw
 * @since 2026-01-14
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final SaResult saResult500 = new SaResult().setCode(HttpStatus.INTERNAL_SERVER_ERROR.value()).setMsg(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());;

    /**
     * 处理参数校验失败（@Valid 注解）
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public SaResult handleValidationException(MethodArgumentNotValidException e) {
        String message = Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage();
        return SaResult.error(message).setCode(HttpStatus.BAD_REQUEST.value());
    }

    /**
     * 处理未登录异常
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(NotLoginException.class)
    public ResponseEntity<SaResult> handleNotLoginException(NotLoginException e) {
        SaResult result = new SaResult().setCode(HttpStatus.UNAUTHORIZED.value()).setMsg("Session expired, please log in again.");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
    }

    /**
     * 处理数据库错误
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(MyBatisSystemException.class)
    public SaResult handleNotLoginException(MyBatisSystemException e) {
        log.error("数据库错误：",e);
        return saResult500;
    }

    /**
     * 处理请求方法不支持异常
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public SaResult handleNotLoginException(HttpRequestMethodNotSupportedException e) {
        return SaResult.error(e.getMessage()).setCode(500);
    }

    /**
     * 处理其他未知异常
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(Exception.class)
    public SaResult handleException(Exception e) {
        log.error("服务错误：", e);
        return saResult500;
    }

    /**
     * 处理运行时异常
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    public SaResult handleRuntimeException(RuntimeException e) {
        log.error("服务错误：", e);
        return SaResult.error(e.getMessage()).setCode(500);
    }
}
