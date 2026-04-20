package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member_recharge_address_change_request.MemberRechargeAddressChangeRequest;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.utils.AgentScopeHelper;
import com.centerser.backend.entity.member_recharge_address_change_request.dto.UpdateMemberRechargeAddressChangeRequestDto;
import com.centerser.backend.entity.member_recharge_address_change_request.vo.MemberRechargeAddressChangeRequestPageVo;
import com.centerser.backend.service.MemberRechargeAddressChangeRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 充值地址变更申请（后台）
 */
@RestController
@RequestMapping("/member-recharge-address-change-requests")
@Tag(name = "充值地址变更申请", description = "会员充值地址变更申请查询")
public class MemberRechargeAddressChangeRequestController {

    private final MemberRechargeAddressChangeRequestService rechargeAddressChangeRequestService;

    public MemberRechargeAddressChangeRequestController(
            MemberRechargeAddressChangeRequestService rechargeAddressChangeRequestService) {
        this.rechargeAddressChangeRequestService = rechargeAddressChangeRequestService;
    }

    @GetMapping
    @Operation(summary = "充值地址变更申请分页", description = "支持会员ID、用户/联系方式关键词、归属代理模糊、申请网络、申请时间范围筛选")
    @OperationLogAnnotation(module = "充值地址变更申请", type = "QUERY", description = "分页查询充值地址变更申请")
    public ApiResult<Page<MemberRechargeAddressChangeRequestPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "会员ID") @RequestParam(name = "memberId", required = false) Long memberId,
            @Schema(description = "关键词：匹配会员用户名或手机号") @RequestParam(name = "keyword", required = false) String keyword,
            @Schema(description = "归属代理账号（模糊）") @RequestParam(name = "agentUsername", required = false)
                    String agentUsername,
            @Schema(description = "申请网络（模糊）") @RequestParam(name = "applyNetwork", required = false) String applyNetwork,
            @Schema(description = "申请时间起", example = "2026-03-01T00:00:00") @RequestParam(name = "createAtStart",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createAtStart,
            @Schema(description = "申请时间止", example = "2026-03-31T23:59:59") @RequestParam(name = "createAtEnd",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createAtEnd,
            @Schema(description = "为 true 时将本页待填写后台网络/地址的记录标为后台已读（用于待办徽标）")
            @RequestParam(name = "markRead", defaultValue = "false") boolean markRead) {
        Page<MemberRechargeAddressChangeRequestPageVo> pageVo =
                rechargeAddressChangeRequestService.pageForAdmin(
                        current,
                        size,
                        memberId,
                        keyword,
                        agentUsername,
                        applyNetwork,
                        createAtStart,
                        createAtEnd,
                        markRead);
        return ApiResult.success(pageVo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "编辑后台网络和后台地址", description = "仅允许编辑 adminNetwork/adminAddress 字段")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "充值地址变更申请", type = "UPDATE", description = "编辑后台网络和后台地址")
    public ApiResult<Void> update(
            @Schema(description = "申请ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateMemberRechargeAddressChangeRequestDto dto) {
        dto.setId(id);
        MemberRechargeAddressChangeRequest existing = rechargeAddressChangeRequestService.getById(id);
        if (existing == null || !isAgentScopeAllowed(existing)) {
            return ApiResult.error("申请记录不存在");
        }
        boolean ok = rechargeAddressChangeRequestService.updateAdminFields(id, dto);
        if (!ok) {
            return ApiResult.error("更新失败");
        }
        return ApiResult.success("更新成功");
    }

    private boolean isAgentScopeAllowed(MemberRechargeAddressChangeRequest entity) {
        User currentUser = AgentScopeHelper.getCurrentUser();
        if (currentUser == null || currentUser.getType() != UserType.agent) {
            return true;
        }
        return currentUser.getId().equals(entity.getAgentUserId());
    }
}
