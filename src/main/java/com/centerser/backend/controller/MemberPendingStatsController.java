package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.MemberPendingStatsVo;
import com.centerser.backend.service.MemberRechargeAddressChangeRequestService;
import com.centerser.backend.service.MemberWithdrawConfigRequestService;
import com.centerser.backend.service.MemberWithdrawalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 会员待办统计（后台）
 */
@RestController
@RequestMapping("/member-pending-stats")
@Tag(name = "会员待办统计", description = "待审核提现、待填写充值地址变更等数量")
public class MemberPendingStatsController {

    private final MemberWithdrawalService memberWithdrawalService;
    private final MemberRechargeAddressChangeRequestService rechargeAddressChangeRequestService;
    private final MemberWithdrawConfigRequestService memberWithdrawConfigRequestService;

    public MemberPendingStatsController(
            MemberWithdrawalService memberWithdrawalService,
            MemberRechargeAddressChangeRequestService rechargeAddressChangeRequestService,
            MemberWithdrawConfigRequestService memberWithdrawConfigRequestService) {
        this.memberWithdrawalService = memberWithdrawalService;
        this.rechargeAddressChangeRequestService = rechargeAddressChangeRequestService;
        this.memberWithdrawConfigRequestService = memberWithdrawConfigRequestService;
    }

    @GetMapping
    @Operation(summary = "会员待办数量", description = "返回待审核提现记录数、后台未填写网络与地址的充值地址变更申请数")
    @OperationLogAnnotation(module = "会员待办统计", type = "QUERY", description = "查询会员待办数量")
    public ApiResult<MemberPendingStatsVo> getPendingCounts() {
        long pendingWithdrawals = memberWithdrawalService.countPending();
        long pendingRechargeFill = rechargeAddressChangeRequestService.countAdminNetworkAndAddressBlank();
        long pendingWithdrawConfigRequests = memberWithdrawConfigRequestService.countPending();
        return ApiResult.success(new MemberPendingStatsVo(
                pendingWithdrawals, pendingRechargeFill, pendingWithdrawConfigRequests));
    }
}
