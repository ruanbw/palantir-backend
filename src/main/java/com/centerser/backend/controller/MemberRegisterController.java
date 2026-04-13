package com.centerser.backend.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.centerser.backend.converter.MemberConverter;
import com.centerser.backend.entity.auth.dto.PwdSignInDto;
import com.centerser.backend.entity.auth.vo.SigninSuccessVo;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.dto.MemberRegisterDto;
import com.centerser.backend.entity.member.vo.MemberDetailVo;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.UserService;
import com.centerser.backend.strategy.MemberAuthStrategy;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 会员注册 / 登录（前台，免登录）
 */
@SaIgnore
@RestController
@RequestMapping("/member-auth")
@Tag(name = "会员前台认证", description = "会员注册与登录")
public class MemberRegisterController {

    private final MemberService memberService;
    private final MemberAuthStrategy memberAuthStrategy;
    private final UserService userService;

    public MemberRegisterController(MemberService memberService, MemberAuthStrategy memberAuthStrategy,
            UserService userService) {
        this.memberService = memberService;
        this.memberAuthStrategy = memberAuthStrategy;
        this.userService = userService;
    }

    @PostMapping("/register")
    @Operation(summary = "会员注册", description = "必须提供有效邀请码 invitationCode（值为会员 username）")
    @Transactional(rollbackFor = Exception.class)
    public ApiResult<MemberDetailVo> register(@Valid @RequestBody MemberRegisterDto dto) {
        if (memberService.isUsernameOccupiedByOther(null, dto.getUsername())) {
            return ApiResult.error("Username already exists");
        }
        if (StringUtils.isNotBlank(dto.getMobile()) && memberService.isMobileOccupiedByOther(null, dto.getMobile())) {
            return ApiResult.error("Mobile number already in use");
        }
        // 邀请码改为验证会员账号
        Member inviterMember = memberService.getByUsername(StringUtils.trim(dto.getInvitationCode()));
        if (inviterMember == null) {
            return ApiResult.error("Invalid invitation code");
        }
        Member member = MemberConverter.INSTANCE.toMember(dto);
        // 设置上级会员ID
        member.setParentMemberId(inviterMember.getId());
        // 设置归属代理与上级会员的代理一致
        member.setAgentUserId(inviterMember.getAgentUserId());
        if (StringUtils.isBlank(dto.getMobile())) {
            member.setMobile(null);
        }
        Member created = memberService.createMember(member, true);
        if (created == null) {
            return ApiResult.error("Registration failed: invalid invitation code or data conflict");
        }
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(created);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        memberService.fillParentMemberInfo(vo);
        return ApiResult.success("Registration successful", vo);
    }

    @PostMapping("/login")
    @Operation(summary = "会员登录", description = "用户名密码登录，颁发 member 体系 token（与后台管理 token 独立）")
    public ApiResult<SigninSuccessVo> login(@Valid @RequestBody PwdSignInDto dto, HttpServletRequest request) {
        return memberAuthStrategy.pwdSignIn(dto, request);
    }

    @GetMapping("/signout")
    @Operation(summary = "会员登出", description = "清除 member 体系登录态")
    public ApiResult<Boolean> signout() {
        memberAuthStrategy.signOut();
        return ApiResult.success(true);
    }
}
