package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.config.satoken.StpMemberUtil;
import com.centerser.backend.converter.MemberRechargeConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member_recharge.MemberRecharge;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.utils.AgentScopeHelper;
import com.centerser.backend.utils.DataMaskingUtil;
import com.centerser.backend.entity.member_recharge.vo.MemberRechargeDetailVo;
import com.centerser.backend.entity.member_recharge.vo.MemberRechargePageVo;
import com.centerser.backend.service.MemberRechargeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 充值记录查询（只读）
 */
@RestController
@RequestMapping("/member-recharges")
@Tag(name = "充值记录", description = "会员充值记录查询")
public class MemberRechargeController {

    private final MemberRechargeService memberRechargeService;

    public MemberRechargeController(MemberRechargeService memberRechargeService) {
        this.memberRechargeService = memberRechargeService;
    }

    @GetMapping
    @Operation(summary = "充值记录分页", description = "支持会员ID、用户/联系方式关键词、归属代理、充值类型、充值时间范围、金额范围筛选")
    @OperationLogAnnotation(module = "充值记录", type = "QUERY", description = "分页查询充值记录")
    public ApiResult<Page<MemberRechargePageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "会员ID") @RequestParam(name = "memberId", required = false) Long memberId,
            @Schema(description = "关键词：匹配会员用户名或联系方式（手机号/邮箱等）") @RequestParam(name = "keyword",
                    required = false) String keyword,
            @Schema(description = "归属代理（模糊）") @RequestParam(name = "agentUsername", required = false) String agentUsername,
            @Schema(description = "充值类型（精确）：recharge / reward / register_reward") @RequestParam(name = "rechargeType", required = false) String rechargeType,
            @Schema(description = "充值时间起", example = "2026-03-01T00:00:00") @RequestParam(name = "rechargeAtStart",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rechargeAtStart,
            @Schema(description = "充值时间止", example = "2026-03-31T23:59:59") @RequestParam(name = "rechargeAtEnd",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rechargeAtEnd,
            @Schema(description = "最小金额") @RequestParam(name = "minAmount", required = false) BigDecimal minAmount,
            @Schema(description = "最大金额") @RequestParam(name = "maxAmount", required = false) BigDecimal maxAmount) {
        Page<MemberRechargePageVo> pageVo = memberRechargeService.pageRecharge(current, size, memberId, keyword,
                agentUsername, rechargeType, rechargeAtStart, rechargeAtEnd, minAmount, maxAmount, null);
        return ApiResult.success(pageVo);
    }

    @GetMapping("/me")
    @Operation(summary = "当前会员充值记录分页", description = "仅查询当前登录会员自己的充值记录")
    @OperationLogAnnotation(module = "充值记录", type = "QUERY", description = "分页查询当前会员充值记录")
    public ApiResult<Page<MemberRechargePageVo>> myPage(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "充值类型（精确）：recharge / reward / register_reward") @RequestParam(name = "rechargeType", required = false) String rechargeType,
            @Schema(description = "充值时间起", example = "2026-03-01T00:00:00") @RequestParam(name = "rechargeAtStart",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rechargeAtStart,
            @Schema(description = "充值时间止", example = "2026-03-31T23:59:59") @RequestParam(name = "rechargeAtEnd",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime rechargeAtEnd,
            @Schema(description = "最小金额") @RequestParam(name = "minAmount", required = false) BigDecimal minAmount,
            @Schema(description = "最大金额") @RequestParam(name = "maxAmount", required = false) BigDecimal maxAmount) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        Page<MemberRechargePageVo> pageVo = memberRechargeService.pageRecharge(current, size, memberId, null, null,
                rechargeType, rechargeAtStart, rechargeAtEnd, minAmount, maxAmount, List.of("chain_bonus"));
        return ApiResult.success(pageVo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "充值记录详情", description = "根据记录ID查询详情")
    @OperationLogAnnotation(module = "充值记录", type = "QUERY", description = "查询充值记录详情")
    public ApiResult<MemberRechargeDetailVo> getById(
            @Schema(description = "充值记录ID", example = "1") @PathVariable("id") Long id) {
        MemberRecharge entity = memberRechargeService.getById(id);
        if (entity == null || !isAgentScopeAllowed(entity)) {
            return ApiResult.error("充值记录不存在");
        }
        return ApiResult.success(maskIfAgent(MemberRechargeConverter.INSTANCE.toDetailVo(entity)));
    }

    private boolean isAgentScopeAllowed(MemberRecharge entity) {
        User currentUser = AgentScopeHelper.getCurrentUser();
        if (currentUser == null || currentUser.getType() != UserType.agent) {
            return true;
        }
        return currentUser.getUsername().equals(entity.getAgentUsername());
    }

    private MemberRechargeDetailVo maskIfAgent(MemberRechargeDetailVo vo) {
        if (vo != null && DataMaskingUtil.shouldMask()) {
            vo.setMemberUsername(DataMaskingUtil.maskUsername(vo.getMemberUsername()));
            vo.setContact(DataMaskingUtil.maskMobile(vo.getContact()));
        }
        return vo;
    }
}
