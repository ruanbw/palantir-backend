package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.config.satoken.StpMemberUtil;
import com.centerser.backend.converter.MemberWithdrawalConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.withdrawal.MemberWithdrawal;
import com.centerser.backend.utils.AgentScopeHelper;
import com.centerser.backend.utils.DataMaskingUtil;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.entity.withdrawal.vo.MemberWithdrawalDetailVo;
import com.centerser.backend.entity.withdrawal.vo.MemberWithdrawalPageVo;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.MemberWithdrawalService;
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

/**
 * 提现记录查询（只读）
 */
@RestController
@RequestMapping("/withdrawals")
@Tag(name = "提现记录", description = "会员提现记录查询")
public class MemberWithdrawalController {

    private final MemberWithdrawalService memberWithdrawalService;

    private final MemberService memberService;

    public MemberWithdrawalController(
            MemberWithdrawalService memberWithdrawalService, MemberService memberService) {
        this.memberWithdrawalService = memberWithdrawalService;
        this.memberService = memberService;
    }

    @GetMapping
    @Operation(summary = "提现记录分页", description = "支持按记录ID、用户名、手机号、钱包地址、状态、提现时间范围筛选")
    @OperationLogAnnotation(module = "提现记录", type = "QUERY", description = "分页查询提现记录")
    public ApiResult<Page<MemberWithdrawalPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "记录ID（截图里的“输入ID查询”）") @RequestParam(name = "id", required = false) Long id,
            @Schema(description = "用户名称（截图里的“输入用户名称查询”）") @RequestParam(name = "memberUsername",
                    required = false) String memberUsername,
            @Schema(description = "手机号（截图里的“输入电话号查询”）") @RequestParam(name = "mobile", required = false) String mobile,
            @Schema(description = "钱包地址（截图里的“输入钱包地址查询”）") @RequestParam(name = "walletAddress",
                    required = false) String walletAddress,
            @Schema(description = "状态（pending/approved/rejected）") @RequestParam(name = "status", required = false) String status,
            @Schema(description = "提现时间起", example = "2026-03-01T00:00:00") @RequestParam(name = "withdrawAtStart",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime withdrawAtStart,
            @Schema(description = "提现时间止", example = "2026-03-31T23:59:59") @RequestParam(name = "withdrawAtEnd",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime withdrawAtEnd,
            @Schema(description = "为 true 时将本页待审核记录标为后台已读（用于待办徽标）")
            @RequestParam(name = "markRead", defaultValue = "false") boolean markRead) {
        Page<MemberWithdrawalPageVo> pageVo = memberWithdrawalService.pageWithdrawal(current, size, null, id, memberUsername,
                mobile, walletAddress, status, withdrawAtStart, withdrawAtEnd, markRead);
        return ApiResult.success(pageVo);
    }

    @GetMapping("/me")
    @Operation(summary = "当前会员提现记录分页", description = "仅查询当前登录会员自己的提现记录")
    @OperationLogAnnotation(module = "提现记录", type = "QUERY", description = "分页查询当前会员提现记录")
    public ApiResult<Page<MemberWithdrawalPageVo>> myPage(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "状态（pending/approved/rejected）") @RequestParam(name = "status", required = false) String status,
            @Schema(description = "提现时间起", example = "2026-03-01T00:00:00") @RequestParam(name = "withdrawAtStart",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime withdrawAtStart,
            @Schema(description = "提现时间止", example = "2026-03-31T23:59:59") @RequestParam(name = "withdrawAtEnd",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime withdrawAtEnd) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        Page<MemberWithdrawalPageVo> pageVo = memberWithdrawalService.pageWithdrawal(current, size, memberId, null,
                null, null, null, status, withdrawAtStart, withdrawAtEnd, false);
        return ApiResult.success(pageVo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "提现记录详情", description = "根据记录ID查询详情")
    @OperationLogAnnotation(module = "提现记录", type = "QUERY", description = "查询提现记录详情")
    public ApiResult<MemberWithdrawalDetailVo> getById(
            @Schema(description = "提现记录ID", example = "1") @PathVariable("id") Long id) {
        MemberWithdrawal entity = memberWithdrawalService.getById(id);
        if (entity == null || !isAgentScopeAllowed(entity)) {
            return ApiResult.error("提现记录不存在");
        }
        return ApiResult.success(maskIfAgent(MemberWithdrawalConverter.INSTANCE.toDetailVo(entity)));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核通过提现记录", description = "根据提现记录ID将状态由 pending 更新为 approved，并在通过时扣减金额")
    @OperationLogAnnotation(module = "提现记录", type = "UPDATE", description = "审核通过提现记录")
    public ApiResult<Void> approve(
            @Schema(description = "提现记录ID", example = "1") @PathVariable("id") Long id) {
        MemberWithdrawal entity = memberWithdrawalService.getById(id);
        if (entity == null || !isAgentScopeAllowed(entity)) {
            return ApiResult.error("提现记录不存在");
        }
        if (!"pending".equalsIgnoreCase(entity.getStatus())) {
            return ApiResult.error("仅 pending 状态可审核通过");
        }
        boolean ok = memberWithdrawalService.approveById(id);
        if (!ok) {
            return ApiResult.error("审核失败");
        }
        return ApiResult.success("审核通过");
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审核拒绝提现记录", description = "根据提现记录ID将状态由 pending 更新为 rejected，并退回冻结金额")
    @OperationLogAnnotation(module = "提现记录", type = "UPDATE", description = "审核拒绝提现记录")
    public ApiResult<Void> reject(
            @Schema(description = "提现记录ID", example = "1") @PathVariable("id") Long id) {
        MemberWithdrawal entity = memberWithdrawalService.getById(id);
        if (entity == null || !isAgentScopeAllowed(entity)) {
            return ApiResult.error("提现记录不存在");
        }
        if (!"pending".equalsIgnoreCase(entity.getStatus())) {
            return ApiResult.error("仅 pending 状态可审核拒绝");
        }
        boolean ok = memberWithdrawalService.rejectById(id);
        if (!ok) {
            return ApiResult.error("审核失败");
        }
        return ApiResult.success("审核拒绝");
    }

    @PostMapping("/grab-shift/on")
    @Operation(
            summary = "启用提款抢单（上班）",
            description = "Redis 写入 true：全局允许会员主动提现；单会员「禁止提现」仍优先，不受影响")
    @OperationLogAnnotation(module = "提现记录", type = "UPDATE", description = "启用提款抢单上班")
    public ApiResult<Void> startWithdrawGrabShift() {
        memberService.startWithdrawGrabShift();
        return ApiResult.success("已上班，会员可申请提现");
    }

    @PostMapping("/grab-shift/off")
    @Operation(
            summary = "启用提款抢单（下班）",
            description = "Redis 写入 false：全局禁止会员主动提现，并清空所有会员的充值网络与充值地址")
    @OperationLogAnnotation(module = "提现记录", type = "UPDATE", description = "提款抢单下班并清空充值地址")
    public ApiResult<Integer> endWithdrawGrabShift() {
        int n = memberService.endWithdrawGrabShift();
        return ApiResult.success("已下班，已禁止提现并清空会员充值地址", n);
    }

    private boolean isAgentScopeAllowed(MemberWithdrawal entity) {
        User currentUser = AgentScopeHelper.getCurrentUser();
        if (currentUser == null || currentUser.getType() != UserType.agent) {
            return true;
        }
        return currentUser.getUsername().equals(entity.getAgentUsername());
    }

    private MemberWithdrawalDetailVo maskIfAgent(MemberWithdrawalDetailVo vo) {
        if (vo != null && DataMaskingUtil.shouldMask()) {
            vo.setMemberUsername(DataMaskingUtil.maskUsername(vo.getMemberUsername()));
            vo.setContact(DataMaskingUtil.maskMobile(vo.getContact()));
        }
        return vo;
    }
}

