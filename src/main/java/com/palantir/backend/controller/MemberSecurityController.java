package com.palantir.backend.controller;

import com.palantir.backend.annotation.OperationLogAnnotation;
import com.palantir.backend.config.satoken.StpMemberUtil;
import com.palantir.backend.entity.common.ApiResult;
import com.palantir.backend.entity.member.dto.ChangeLoginPasswordDto;
import com.palantir.backend.entity.member.dto.ChangeTradePasswordDto;
import com.palantir.backend.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * 会员安全设置（前台，需登录）
 */
@RestController
@RequestMapping("/member-security")
@Tag(name = "会员安全", description = "会员安全设置")
public class MemberSecurityController {

    private final MemberService memberService;

    public MemberSecurityController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/trade-password")
    @Operation(summary = "修改交易密码", description = "传入旧交易密码与新交易密码，校验通过后更新")
    @OperationLogAnnotation(module = "会员安全", type = "UPDATE", description = "会员修改交易密码")
    public ApiResult<Boolean> changeTradePassword(@Valid @RequestBody ChangeTradePasswordDto dto) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        Optional<String> err = memberService.changeTradePassword(memberId, dto.getOldPassword(), dto.getNewPassword());
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        return ApiResult.success("Updated successfully", true);
    }

    @PostMapping("/login-password")
    @Operation(summary = "修改登录密码", description = "传入旧登录密码与新登录密码，校验通过后更新")
    @OperationLogAnnotation(module = "会员安全", type = "UPDATE", description = "会员修改登录密码")
    public ApiResult<Boolean> changeLoginPassword(@Valid @RequestBody ChangeLoginPasswordDto dto) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        Optional<String> err = memberService.changeLoginPassword(memberId, dto.getOldPassword(), dto.getNewPassword());
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        return ApiResult.success("Updated successfully", true);
    }
}

