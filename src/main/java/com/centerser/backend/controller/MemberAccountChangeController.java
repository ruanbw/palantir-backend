package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.optimization.vo.OptimizationRecordVo;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.OptimizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 会员账变记录查询（后台）
 */
@RestController
@RequestMapping("/member-account-changes")
@Tag(name = "会员账变", description = "会员账变记录查询")
public class MemberAccountChangeController {

    private final OptimizationService optimizationService;
    private final MemberService memberService;

    public MemberAccountChangeController(OptimizationService optimizationService, MemberService memberService) {
        this.optimizationService = optimizationService;
        this.memberService = memberService;
    }

    @GetMapping
    @Operation(summary = "会员账变分页", description = "分页查询指定会员的账变记录（基于优化记录）")
    @OperationLogAnnotation(module = "会员账变", type = "QUERY", description = "分页查询会员账变记录")
    public ApiResult<Page<OptimizationRecordVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "会员ID") @RequestParam(name = "memberId") Long memberId) {
        if (memberService.getAccessibleById(memberId) == null) {
            return ApiResult.error("会员不存在");
        }
        Page<OptimizationRecordVo> pageVo = optimizationService.pageByMemberId(memberId, current, size);
        return ApiResult.success(pageVo);
    }
}
