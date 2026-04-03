package com.centerser.backend.controller;

import com.centerser.backend.config.satoken.StpMemberUtil;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.login_log.LoginLogEntity;
import com.centerser.backend.service.LoginLogService;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 会员登录日志
 */
@RestController
@RequestMapping("/login-logs")
@Tag(name = "会员登录日志", description = "会员登录日志相关接口")
public class LoginLogController {

    private final LoginLogService loginLogService;

    public LoginLogController(LoginLogService loginLogService) {
        this.loginLogService = loginLogService;
    }

    @GetMapping("/latest")
    @Operation(summary = "获取最新登录日志", description = "获取最新 N 条会员登录日志，默认 10 条；可按 memberId 筛选")
    public ApiResult<List<LoginLogEntity>> latest(
            @Schema(description = "返回条数（默认10，最大100）", example = "10") @RequestParam(name = "limit", defaultValue = "10") Integer limit
    ) {
        int safeLimit = limit == null ? 10 : Math.min(Math.max(limit, 1), 100);

        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();

        List<LoginLogEntity> list = loginLogService.lambdaQuery()
                .eq(memberId != null, LoginLogEntity::getMemberId, memberId)
                .orderByDesc(LoginLogEntity::getId)
                .last("LIMIT " + safeLimit)
                .list();

        return ApiResult.success(list);
    }
}

