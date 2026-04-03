package com.centerser.backend.strategy;

import cn.dev33.satoken.stp.StpUtil;

import com.centerser.backend.constant.SaSessionConstant;
import com.centerser.backend.entity.auth.dto.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import com.centerser.backend.entity.auth.vo.SigninSuccessVo;
import com.centerser.backend.entity.auth.vo.PwdSigninResultVo;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserStatus;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.entity.auth_login_request.AuthLoginRequest;
import com.centerser.backend.entity.auth_login_request.AuthLoginRequestStatus;
import com.centerser.backend.service.AuthLoginRequestService;
import com.centerser.backend.service.UserService;
import com.centerser.backend.service.UserPermissionCacheService;
import com.centerser.backend.utils.EncryptionUtil;
import com.centerser.backend.utils.IPUtil;
import com.centerser.backend.sse.LoginRequestSseHub;

import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

/**
 * 认证策略
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Component
public class AuthStrategy {

    private final UserService userService;
    private final UserPermissionCacheService userPermissionCacheService;
    private final AuthLoginRequestService authLoginRequestService;
    private final LoginRequestSseHub loginRequestSseHub;

    public AuthStrategy(
            UserService userService,
            UserPermissionCacheService userPermissionCacheService,
            AuthLoginRequestService authLoginRequestService,
            LoginRequestSseHub loginRequestSseHub
    ) {
        this.userService = userService;
        this.userPermissionCacheService = userPermissionCacheService;
        this.authLoginRequestService = authLoginRequestService;
        this.loginRequestSseHub = loginRequestSseHub;
    }

    private SigninSuccessVo login(Object userId) {
        StpUtil.login(userId);

        SigninSuccessVo respones = new SigninSuccessVo();
        respones.setTokenName(StpUtil.getTokenName());
        respones.setAccessToken(StpUtil.getTokenValue());
        respones.setExpiresIn(StpUtil.getTokenTimeout());
        return respones;
    }

    /**
     * 为指定系统用户签发后台 token（不做用户名密码校验）
     */
    public SigninSuccessVo issueTokenForUserId(Long userId) {
        // 删除用户权限缓存
        userPermissionCacheService.evictUserCache(userId);

        SigninSuccessVo response = login(userId);

        User sessionUser = userService.getById(userId);
        if (sessionUser != null) {
            sessionUser.setPassword(null);
        }
        // 缓存用户信息到 SaSession 中
        StpUtil.getSession().set(SaSessionConstant.CURRENT_USER, sessionUser);
        return response;
    }

    public void simpleSignOut() {
        StpUtil.logout();
    }

    /**
     * 密码登录
     *
     * @param dto 密码登录请求实体
     * @return 登录成功响应
     */
    public ApiResult<PwdSigninResultVo> pwdSignIn(PwdSignInDto dto, HttpServletRequest request) {
        String username = dto.getUsername();
        User user = userService.getUserByUserName(username);
        if (user == null || !StringUtils.equals(user.getStatus().getValue(), UserStatus.normal.getValue())) {
            return ApiResult.error("用户不存在");
        }
        boolean ok = EncryptionUtil.checkToSalt(dto.getPassword(), user.getPassword());
        if (!ok) {
            return ApiResult.error("账号密码错误");
        }

        String loginType = StringUtils.defaultIfBlank(dto.getLoginType(), "SYSTEM");
        if ("AGENT".equalsIgnoreCase(loginType)) {
            // 代理登录：要求用户类型为 agent
            if (user.getType() == null || !UserType.agent.getValue().equals(user.getType().getValue())) {
                return ApiResult.error("非代理用户不可使用代理登录");
            }

            AuthLoginRequest req = new AuthLoginRequest();
            req.setRequestId(UUID.randomUUID().toString().replace("-", ""));
            req.setUserId(user.getId());
            req.setUsername(user.getUsername());
            req.setLoginType("AGENT");
            req.setStatus(AuthLoginRequestStatus.pending);
            req.setIp(IPUtil.getClientIp(request));
            req.setUserAgent(request.getHeader("User-Agent"));
            authLoginRequestService.save(req);
            loginRequestSseHub.broadcastLoginRequestCreated(req);

            PwdSigninResultVo vo = new PwdSigninResultVo();
            vo.setStatus("pending");
            vo.setRequestId(req.getRequestId());
            vo.setMessage("等待后台允许登录");
            return ApiResult.success(vo);
        }

        // SYSTEM：立即登录并返回 token
        SigninSuccessVo response = issueTokenForUserId(user.getId());
        PwdSigninResultVo vo = new PwdSigninResultVo();
        vo.setStatus("allowed");
        vo.setTokenName(response.getTokenName());
        vo.setAccessToken(response.getAccessToken());
        vo.setExpiresIn(response.getExpiresIn());
        return ApiResult.success(vo);
    }

    /**
     * 密码注册
     *
     * @param dto 密码注册请求实体
     * @return 注册成功响应
     */
    public ApiResult<Void> pwdSignup(PwdSignupDto dto) {
        String username = dto.getUsername();
        User user = userService.getUserByUserName(username);
        if (user != null) {
            return ApiResult.error("用户已存在");
        }
        userService.insertSimpleSignUp(username, dto.getPassword());
        return ApiResult.success();
    }
}
