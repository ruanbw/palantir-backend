package com.centerser.backend.controller;

import com.centerser.backend.config.satoken.StpMemberUtil;
import com.centerser.backend.converter.MemberConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.dto.MemberWithdrawDto;
import com.centerser.backend.entity.member.dto.UpdateWithdrawConfigDto;
import com.centerser.backend.entity.member_recharge_address_change_request.MemberRechargeAddressChangeApplyResult;
import com.centerser.backend.entity.member_recharge_address_change_request.dto.ApplyRechargeAddressChangeDto;
import com.centerser.backend.entity.member_withdraw_config_request.MemberWithdrawConfigRequest;
import com.centerser.backend.entity.member_withdraw_config_request.dto.ApplyMemberWithdrawConfigRequestDto;
import com.centerser.backend.entity.member.vo.MemberDetailVo;
import com.centerser.backend.mapper.OptimizationRecordMapper;
import com.centerser.backend.service.MemberRechargeAddressChangeRequestService;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.MemberWithdrawConfigRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

/**
 * 会员个人中心（前台，需登录）
 */
@RestController
@RequestMapping("/member")
@Tag(name = "会员个人中心", description = "当前登录会员信息")
public class MemberProfileController {

    private final MemberService memberService;
    private final MemberRechargeAddressChangeRequestService rechargeAddressChangeRequestService;
    private final MemberWithdrawConfigRequestService memberWithdrawConfigRequestService;
    private final OptimizationRecordMapper optimizationRecordMapper;

    public MemberProfileController(
            MemberService memberService,
            MemberRechargeAddressChangeRequestService rechargeAddressChangeRequestService,
            MemberWithdrawConfigRequestService memberWithdrawConfigRequestService,
            OptimizationRecordMapper optimizationRecordMapper) {
        this.memberService = memberService;
        this.rechargeAddressChangeRequestService = rechargeAddressChangeRequestService;
        this.memberWithdrawConfigRequestService = memberWithdrawConfigRequestService;
        this.optimizationRecordMapper = optimizationRecordMapper;
    }

    @GetMapping("/info")
    @Operation(summary = "当前会员信息", description = "获取当前登录会员的个人资料与资产概要")
    public ApiResult<MemberDetailVo> info() {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        Member member = memberService.getById(memberId);
        if (member == null) {
            return ApiResult.error(401,"Member not found");
        }
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(member);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        memberService.fillTaskProgress(vo);
        memberService.fillTotalProfit(vo);

        // 计算今日收益（今日 00:00:00 到 23:59:59）
        LocalDateTime todayStart = LocalDateTime.now(ZoneId.of("Australia/Sydney")).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime todayEnd = todayStart.plusDays(1);
        BigDecimal todayProfit = optimizationRecordMapper.sumProfitByMemberIdAndTimeRange(memberId, todayStart, todayEnd);
        vo.setTodayProfit(todayProfit != null ? todayProfit.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);

        long pendingCount = memberWithdrawConfigRequestService.countPendingByMember(memberId);
        vo.setPendingWithdrawConfigRequestCount(pendingCount);
        if (pendingCount > 0) {
            MemberWithdrawConfigRequest pendingRequest =
                    memberWithdrawConfigRequestService.getLatestPendingByMember(memberId);
            if (pendingRequest != null) {
                vo.setPendingWithdrawConfigRequestNetwork(pendingRequest.getApplyNetwork());
                vo.setPendingWithdrawConfigRequestCurrency(pendingRequest.getApplyCurrency());
                vo.setPendingWithdrawConfigRequestAddress(pendingRequest.getApplyAddress());
                vo.setPendingWithdrawConfigRequestCreateAt(pendingRequest.getCreateAt());
            }
        }
        return ApiResult.success(vo);
    }

    @PostMapping("/withdraw-config")
    @Operation(summary = "设置提现网络、币种和地址", description = "该接口已停用，会员端需改为提交提现钱包设置申请")
    public ApiResult<Boolean> updateWithdrawConfig(@Valid @RequestBody UpdateWithdrawConfigDto dto) {
        return ApiResult.error("Please submit via wallet settings request; it will take effect after approval");
    }

    @PostMapping("/withdraw-config-requests")
    @Operation(summary = "提交提现钱包设置申请", description = "会员提交提现网络、提现币种与提现地址，后台审核通过后才写入会员实体")
    public ApiResult<Boolean> submitWithdrawConfigRequest(
            @Valid @RequestBody ApplyMemberWithdrawConfigRequestDto dto) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        Optional<String> err = memberWithdrawConfigRequestService.applyByMember(
                memberId, dto.getApplyNetwork(), dto.getApplyCurrency(), dto.getApplyAddress());
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        return ApiResult.success("Request submitted", true);
    }

    @PostMapping("/withdraw")
    @Operation(summary = "发起提现", description = "输入提现金额与交易密码，校验通过后写入提现记录并扣减可用余额")
    public ApiResult<Boolean> withdraw(@Valid @RequestBody MemberWithdrawDto dto) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        Optional<String> err = memberService.memberWithdraw(memberId, dto.getAmount(), dto.getTradePassword());
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        return ApiResult.success("Withdrawal request submitted", true);
    }

    @PostMapping("/recharge-address-change-requests")
    @Operation(summary = "提交充值地址变更申请", description = "仅需填写希望使用的充值网络，归属代理与会员 id 由服务端根据当前登录会员填充")
    public ApiResult<Long> submitRechargeAddressChange(@Valid @RequestBody ApplyRechargeAddressChangeDto dto) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        MemberRechargeAddressChangeApplyResult result =
                rechargeAddressChangeRequestService.applyByMember(memberId, dto.getApplyNetwork());
        if (!result.isSuccess()) {
            return ApiResult.error(result.getErrorMessage());
        }
        return ApiResult.success("Submitted successfully", result.getRequestId());
    }
}
