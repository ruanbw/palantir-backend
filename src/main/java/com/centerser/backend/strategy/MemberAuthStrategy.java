package com.centerser.backend.strategy;

import cn.dev33.satoken.stp.StpUtil;
import com.centerser.backend.config.satoken.StpMemberUtil;
import com.centerser.backend.constant.SaSessionConstant;
import com.centerser.backend.entity.auth.dto.PwdSignInDto;
import com.centerser.backend.entity.auth.vo.SigninSuccessVo;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.MemberStatus;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.LoginLogService;
import com.centerser.backend.utils.EncryptionUtil;
import com.centerser.backend.utils.IPUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * 前台会员认证（独立 StpLogic：member，与后台 {@link StpUtil} 并存）
 */
@Component
public class MemberAuthStrategy {

    private final MemberService memberService;
    private final LoginLogService loginLogService;

    public MemberAuthStrategy(MemberService memberService, LoginLogService loginLogService) {
        this.memberService = memberService;
        this.loginLogService = loginLogService;
    }

    /**
     * 会员密码登录
     */
    public ApiResult<SigninSuccessVo> pwdSignIn(PwdSignInDto dto, HttpServletRequest request) {
        Member member = memberService.getByUsername(dto.getUsername());
        if (member == null) {
            return ApiResult.error("User does not exist");
        }
        boolean ok = EncryptionUtil.checkToSalt(dto.getPassword(), member.getPassword());
        if (!ok) {
            return ApiResult.error("Incorrect username or password");
        }

        // 状态校验：仅 normal 允许登录；pending 表示未激活或后台停用登录
        String status = member.getStatus();
        if (!MemberStatus.normal.getValue().equals(status)) {
            return ApiResult.error("Account not activated");
        }

        String clientIp = IPUtil.getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        memberService.recordLogin(member.getId(), clientIp);
        loginLogService.recordLogin(member.getId(), clientIp, userAgent);

        Member sessionMember = memberService.getById(member.getId());
        if (sessionMember != null) {
            sessionMember.setPassword(null);
        }

        StpMemberUtil.STP_MEMBER.login(member.getId());
        if (sessionMember != null) {
            StpMemberUtil.STP_MEMBER.getSession().set(SaSessionConstant.CURRENT_MEMBER, sessionMember);
        }

        SigninSuccessVo response = new SigninSuccessVo();
        response.setTokenName(StpMemberUtil.STP_MEMBER.getTokenName());
        response.setAccessToken(StpMemberUtil.STP_MEMBER.getTokenValue());
        response.setExpiresIn(StpMemberUtil.STP_MEMBER.getTokenTimeout());
        return ApiResult.success(response);
    }

    /**
     * 会员登出（仅清除 member 体系登录态）
     */
    public void signOut() {
        StpMemberUtil.STP_MEMBER.logout();
    }
}
