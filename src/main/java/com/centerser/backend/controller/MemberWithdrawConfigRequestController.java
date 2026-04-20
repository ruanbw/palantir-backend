package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member_withdraw_config_request.MemberWithdrawConfigRequest;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.utils.AgentScopeHelper;
import com.centerser.backend.entity.member_withdraw_config_request.vo.MemberWithdrawConfigRequestPageVo;
import com.centerser.backend.service.MemberWithdrawConfigRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 提现钱包设置申请（后台）
 */
@RestController
@RequestMapping("/member-withdraw-config-requests")
@Tag(name = "提现钱包设置申请", description = "会员提现钱包设置申请审核")
public class MemberWithdrawConfigRequestController {

    private final MemberWithdrawConfigRequestService memberWithdrawConfigRequestService;

    public MemberWithdrawConfigRequestController(MemberWithdrawConfigRequestService memberWithdrawConfigRequestService) {
        this.memberWithdrawConfigRequestService = memberWithdrawConfigRequestService;
    }

    @GetMapping
    @Operation(summary = "提现钱包设置申请分页", description = "支持会员ID、用户名/手机号、归属代理、网络、币种、状态、申请时间范围筛选")
    @OperationLogAnnotation(module = "提现钱包设置申请", type = "QUERY", description = "分页查询提现钱包设置申请")
    public ApiResult<Page<MemberWithdrawConfigRequestPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "会员ID") @RequestParam(name = "memberId", required = false) Long memberId,
            @Schema(description = "关键词：匹配会员用户名或手机号") @RequestParam(name = "keyword", required = false) String keyword,
            @Schema(description = "归属代理账号（模糊）") @RequestParam(name = "agentUsername", required = false)
                    String agentUsername,
            @Schema(description = "申请网络（模糊）") @RequestParam(name = "applyNetwork", required = false) String applyNetwork,
            @Schema(description = "申请币种（模糊）") @RequestParam(name = "applyCurrency", required = false) String applyCurrency,
            @Schema(description = "状态（pending/approved/rejected）") @RequestParam(name = "status", required = false)
                    String status,
            @Schema(description = "申请时间起", example = "2026-03-01T00:00:00") @RequestParam(name = "createAtStart",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createAtStart,
            @Schema(description = "申请时间止", example = "2026-03-31T23:59:59") @RequestParam(name = "createAtEnd",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createAtEnd,
            @Schema(description = "为 true 时将本页待审核申请标为后台已读（用于待办徽标）")
            @RequestParam(name = "markRead", defaultValue = "false") boolean markRead) {
        return ApiResult.success(memberWithdrawConfigRequestService.pageForAdmin(
                current,
                size,
                memberId,
                keyword,
                agentUsername,
                applyNetwork,
                applyCurrency,
                status,
                createAtStart,
                createAtEnd,
                markRead));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核通过提现钱包设置申请", description = "通过后把申请中的提现网络、币种、地址写入会员实体")
    @OperationLogAnnotation(module = "提现钱包设置申请", type = "UPDATE", description = "审核通过提现钱包设置申请")
    public ApiResult<Void> approve(
            @Schema(description = "申请ID", example = "1") @PathVariable("id") Long id) {
        MemberWithdrawConfigRequest entity = memberWithdrawConfigRequestService.getById(id);
        if (entity == null || !isAgentScopeAllowed(entity)) {
            return ApiResult.error("申请记录不存在");
        }
        Optional<String> err = memberWithdrawConfigRequestService.approveById(id);
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        return ApiResult.success("审核通过");
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "拒绝提现钱包设置申请", description = "将申请状态由 pending 更新为 rejected")
    @OperationLogAnnotation(module = "提现钱包设置申请", type = "UPDATE", description = "拒绝提现钱包设置申请")
    public ApiResult<Void> reject(
            @Schema(description = "申请ID", example = "1") @PathVariable("id") Long id) {
        MemberWithdrawConfigRequest entity = memberWithdrawConfigRequestService.getById(id);
        if (entity == null || !isAgentScopeAllowed(entity)) {
            return ApiResult.error("申请记录不存在");
        }
        Optional<String> err = memberWithdrawConfigRequestService.rejectById(id);
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        return ApiResult.success("已拒绝");
    }

    private boolean isAgentScopeAllowed(MemberWithdrawConfigRequest entity) {
        User currentUser = AgentScopeHelper.getCurrentUser();
        if (currentUser == null || currentUser.getType() != UserType.agent) {
            return true;
        }
        return currentUser.getId().equals(entity.getAgentUserId());
    }
}
