package com.centerser.backend.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.centerser.backend.entity.auth.dto.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import com.centerser.backend.entity.auth.vo.SigninSuccessVo;
import com.centerser.backend.entity.auth.vo.PwdSigninResultVo;
import com.centerser.backend.entity.auth.vo.LoginRequestStatusVo;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.strategy.AuthStrategy;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import cn.dev33.satoken.annotation.SaIgnore;
import com.centerser.backend.entity.auth_login_request.AuthLoginRequest;
import com.centerser.backend.entity.auth_login_request.AuthLoginRequestStatus;
import com.centerser.backend.sse.LoginRequestSseHub;
import com.centerser.backend.service.AuthLoginRequestService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 认证接口
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Tag(name = "认证", description = "用户认证相关接口")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthStrategy authStrategy;
    private final AuthLoginRequestService authLoginRequestService;
    private final LoginRequestSseHub loginRequestSseHub;

    public AuthController(
            AuthStrategy authStrategy,
            AuthLoginRequestService authLoginRequestService,
            LoginRequestSseHub loginRequestSseHub
    ) {
        this.authStrategy = authStrategy;
        this.authLoginRequestService = authLoginRequestService;
        this.loginRequestSseHub = loginRequestSseHub;
    }

    /**
     * 密码登录
     * 
     * @param dto 密码登录请求实体
     * @return 登录成功响应
     */
    @Operation(summary = "密码登录", description = "通过密码登录")
    @SaIgnore
    @PostMapping("/pwd_signin")
    public ApiResult<PwdSigninResultVo> pwdSignin(@RequestBody @Valid PwdSignInDto dto, HttpServletRequest request) {
        return authStrategy.pwdSignIn(dto, request);
    }

    @Operation(summary = "代理登录请求 SSE", description = "管理员端保持连接：收到代理登录请求后推送事件")
    @GetMapping(value = "/login-requests/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamLoginRequests() {
        String tokenValue = StpUtil.getTokenValue();
        return loginRequestSseHub.register(tokenValue);
    }

    /**
     * 密码注册
     * 
     * @param dto 密码注册请求实体
     * @return 是否成功
     */
    @Operation(summary = "密码注册", description = "通过密码注册新用户")
    @SaIgnore
    @PostMapping("/pwd_signup")
    public ApiResult<Void> pwdSignup(@RequestBody @Valid PwdSignupDto dto) {
        return authStrategy.pwdSignup(dto);
    }

    /**
     * 登出
     * 
     * @return 是否成功
     */
    @Operation(summary = "登出", description = "用户登出")
    @GetMapping("/signout")
    public ApiResult<Boolean> simpleAuth() {
        authStrategy.simpleSignOut();
        return ApiResult.success(true);
    }

    @Operation(summary = "查询登录请求状态", description = "代理登录轮询接口：pending/allowed/denied；allowed 时返回 token")
    @SaIgnore
    @GetMapping("/login-requests/{requestId}")
    public ApiResult<LoginRequestStatusVo> getLoginRequestStatus(@PathVariable("requestId") String requestId) {
        AuthLoginRequest req = authLoginRequestService.lambdaQuery()
                .eq(AuthLoginRequest::getRequestId, requestId)
                .one();
        if (req == null) {
            return ApiResult.error("请求不存在");
        }

        LoginRequestStatusVo vo = new LoginRequestStatusVo();
        if (req.getStatus() == AuthLoginRequestStatus.denied) {
            vo.setStatus("denied");
            vo.setMessage(req.getMessage());
            return ApiResult.success(vo);
        }
        if (req.getStatus() == AuthLoginRequestStatus.pending) {
            vo.setStatus("pending");
            return ApiResult.success(vo);
        }
        if (req.getStatus() == AuthLoginRequestStatus.allowed) {
            // 签发 token，并标记 consumed，避免重复领取
            SigninSuccessVo token = authStrategy.issueTokenForUserId(req.getUserId());
            vo.setStatus("allowed");
            vo.setTokenName(token.getTokenName());
            vo.setAccessToken(token.getAccessToken());
            vo.setExpiresIn(token.getExpiresIn());
            authLoginRequestService.lambdaUpdate()
                    .eq(AuthLoginRequest::getId, req.getId())
                    .set(AuthLoginRequest::getStatus, AuthLoginRequestStatus.consumed)
                    .update();
            return ApiResult.success(vo);
        }

        // consumed 或未知：视为 denied（避免重复领取 token）
        vo.setStatus("denied");
        vo.setMessage("登录请求已失效");
        return ApiResult.success(vo);
    }

    @Operation(summary = "登录请求列表", description = "系统管理-代理登录审核列表（建议只查询 pending）")
    @GetMapping("/login-requests")
    public ApiResult<List<AuthLoginRequest>> listLoginRequests(
            @RequestParam(name = "requestId", required = false) String requestId,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "loginType", required = false) String loginType,
            @RequestParam(name = "username", required = false) String username
    ) {
        LambdaQueryWrapper<AuthLoginRequest> qw = new LambdaQueryWrapper<>();
        if (requestId != null && !requestId.isBlank()) {
            qw.eq(AuthLoginRequest::getRequestId, requestId.trim());
        }
        if (status != null && !status.isBlank()) {
            String s = status.trim().toLowerCase();
            AuthLoginRequestStatus st = switch (s) {
                case "pending" -> AuthLoginRequestStatus.pending;
                case "allowed" -> AuthLoginRequestStatus.allowed;
                case "denied" -> AuthLoginRequestStatus.denied;
                case "consumed" -> AuthLoginRequestStatus.consumed;
                default -> null;
            };
            if (st != null) {
                qw.eq(AuthLoginRequest::getStatus, st);
            }
        }
        if (loginType != null && !loginType.isBlank()) {
            qw.eq(AuthLoginRequest::getLoginType, loginType.trim());
        }
        if (username != null && !username.isBlank()) {
            qw.like(AuthLoginRequest::getUsername, username.trim());
        }
        qw.orderByDesc(AuthLoginRequest::getId);
        return ApiResult.success(authLoginRequestService.list(qw));
    }

    @Operation(summary = "允许代理登录", description = "系统管理-代理登录审核：允许登录")
    @PostMapping("/login-requests/{requestId}/approve")
    public ApiResult<Boolean> approve(@PathVariable("requestId") String requestId) {
        boolean ok = authLoginRequestService.lambdaUpdate()
                .eq(AuthLoginRequest::getRequestId, requestId)
                .eq(AuthLoginRequest::getStatus, AuthLoginRequestStatus.pending)
                .set(AuthLoginRequest::getStatus, AuthLoginRequestStatus.allowed)
                .update();
        return ApiResult.success(ok);
    }

    public static class RejectDto {
        public String reason;
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    @Operation(summary = "拒绝代理登录", description = "系统管理-代理登录审核：拒绝登录（可带 reason）")
    @PostMapping("/login-requests/{requestId}/reject")
    public ApiResult<Boolean> reject(
            @PathVariable("requestId") String requestId,
            @RequestBody(required = false) RejectDto body
    ) {
        String reason = body == null ? null : body.getReason();
        boolean ok = authLoginRequestService.lambdaUpdate()
                .eq(AuthLoginRequest::getRequestId, requestId)
                .eq(AuthLoginRequest::getStatus, AuthLoginRequestStatus.pending)
                .set(AuthLoginRequest::getStatus, AuthLoginRequestStatus.denied)
                .set(AuthLoginRequest::getMessage, reason)
                .update();
        return ApiResult.success(ok);
    }
}
