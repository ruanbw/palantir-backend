package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.annotation.RequireAgentPermission;
import com.centerser.backend.converter.MemberConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.dto.AdminMemberRechargeAddressDto;
import com.centerser.backend.entity.member.dto.MemberBalanceAdjustDto;
import com.centerser.backend.entity.member.dto.MemberChainDto;
import com.centerser.backend.entity.member.dto.MemberComboCountDto;
import com.centerser.backend.entity.member.dto.MemberGiftBalanceDto;
import com.centerser.backend.entity.member.dto.SaveMemberDto;
import com.centerser.backend.entity.member.dto.UpdateMemberDto;
import com.centerser.backend.entity.member.vo.MemberDetailVo;
import com.centerser.backend.entity.member.vo.MemberPageVo;
import com.centerser.backend.entity.member.vo.MemberRelationVo;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.UserService;
import com.centerser.backend.utils.AgentScopeHelper;
import com.centerser.backend.utils.DataMaskingUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

/**
 * 会员管理（后台）
 */
@RestController
@RequestMapping("/members")
@Tag(name = "会员管理", description = "会员管理相关接口")
public class MemberController {

    private final MemberService memberService;
    private final UserService userService;
    private final com.centerser.backend.service.MemberTaskService memberTaskService;

    public MemberController(MemberService memberService, UserService userService,
            com.centerser.backend.service.MemberTaskService memberTaskService) {
        this.memberService = memberService;
        this.userService = userService;
        this.memberTaskService = memberTaskService;
    }

    @GetMapping
    @Operation(summary = "会员分页列表", description = "分页查询会员列表")
    @OperationLogAnnotation(module = "会员管理", type = "QUERY", description = "分页查询会员列表")
    public ApiResult<Page<MemberPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "用户名（模糊）") @RequestParam(name = "username", required = false) String username,
            @Schema(description = "手机号（模糊）") @RequestParam(name = "mobile", required = false) String mobile,
            @Schema(description = "VIP等级ID（t_vip_level.id）") @RequestParam(name = "vipLevel", required = false) Long vipLevel,
            @Schema(description = "账号类型（test / formal）") @RequestParam(name = "accountKind", required = false) String accountKind,
            @Schema(description = "IP（模糊）") @RequestParam(name = "ip", required = false) String ip
    ) {
        Page<MemberPageVo> pageVo = memberService.pageMember(current, size, username, mobile, vipLevel, accountKind, ip);
        return ApiResult.success(pageVo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "会员详情", description = "根据ID查询会员详情")
    @OperationLogAnnotation(module = "会员管理", type = "QUERY", description = "根据ID查询会员详情")
    public ApiResult<MemberDetailVo> getById(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id) {
        Member member = memberService.getAccessibleById(id);
        if (member == null) {
            return ApiResult.error("会员不存在");
        }
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(member);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        memberService.fillParentMemberInfo(vo);
        memberService.fillTotalProfit(vo);
        return ApiResult.success(maskIfAgent(vo));
    }

    @PostMapping
    @Operation(summary = "创建会员", description = "后台创建会员；inviterMemberUsername为上级会员账号（可选），agentUsername为归属代理账号（可选，无效值则不填）")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "会员管理", type = "CREATE", description = "后台创建会员")
    public ApiResult<MemberDetailVo> create(@Valid @RequestBody SaveMemberDto dto) {
        if (memberService.isUsernameOccupiedByOther(null, dto.getUsername())) {
            return ApiResult.error("用户名已存在");
        }
        if (StringUtils.isNotBlank(dto.getMobile()) && memberService.isMobileOccupiedByOther(null, dto.getMobile())) {
            return ApiResult.error("手机号已被占用");
        }

        Member member = MemberConverter.INSTANCE.toMember(dto);

        // 代理用户创建会员时自动归属到自己
        User currentUser = AgentScopeHelper.getCurrentUser();
        if (currentUser != null && currentUser.getType() == UserType.agent) {
            member.setAgentUserId(currentUser.getId());
        }

        // 处理上级会员（邀请人）
        if (StringUtils.isNotBlank(dto.getInviterMemberUsername())) {
            Member inviter = memberService.getByUsername(StringUtils.trim(dto.getInviterMemberUsername()));
            if (inviter == null) {
                return ApiResult.error("邀请人会员账号无效");
            }
            member.setParentMemberId(inviter.getId());
            member.setAgentUserId(inviter.getAgentUserId());
        }

        Member created = memberService.createMember(member, false);
        if (created == null) {
            return ApiResult.error("创建失败");
        }
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(created);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        memberService.fillParentMemberInfo(vo);
        return ApiResult.success("创建成功", maskIfAgent(vo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新会员", description = "更新会员信息（不含是否允许登录，该项请用「切换允许登录」接口）；agentUsername传入则更新归属代理")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "更新会员信息")
    public ApiResult<MemberDetailVo> update(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateMemberDto dto) {
        dto.setId(id);
        Member existing = memberService.getAccessibleById(id);
        if (existing == null) {
            return ApiResult.error("会员不存在");
        }
        // 编辑会员时代理账号处理在 updateMember 方法中处理
        if (!memberService.updateMember(dto)) {
            return ApiResult.error("更新失败，请检查手机号是否冲突");
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        memberService.fillParentMemberInfo(vo);
        return ApiResult.success("更新成功", maskIfAgent(vo));
    }

    @PostMapping("/{id}/recharge-address")
    @Operation(summary = "设置充值地址", description = "后台为指定会员设置充值网络与充值地址")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "后台设置会员充值地址")
    public ApiResult<MemberDetailVo> setRechargeAddress(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody AdminMemberRechargeAddressDto dto) {
        Member existing = memberService.getAccessibleById(id);
        if (existing == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.adminUpdateRechargeAddress(
                id,
                dto.getRechargeNetwork() == null ? null : dto.getRechargeNetwork().trim(),
                dto.getRechargeAddress() == null ? null : dto.getRechargeAddress().trim());
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("设置成功", maskIfAgent(vo));
    }

    @PostMapping("/{id}/balance-adjust")
    @Operation(summary = "后台加扣款", description = "金额为正：写入充值管理并增加可用余额；金额为负：写入提现管理并扣减可用余额")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "后台会员余额加扣款")
    @RequireAgentPermission("member:balance:adjust")
    public ApiResult<MemberDetailVo> balanceAdjust(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody MemberBalanceAdjustDto dto) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.adminAdjustBalance(id, dto.getAmount());
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("操作成功", maskIfAgent(vo));
    }

    @PostMapping("/{id}/gift-balance")
    @Operation(summary = "后台赠送余额", description = "仅允许正数；增加可用余额并在充值记录中写入，类型为后台赠送")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "后台赠送会员余额")
    @RequireAgentPermission("member:balance:gift")
    public ApiResult<MemberDetailVo> giftBalance(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody MemberGiftBalanceDto dto) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.adminGiftBalance(id, dto.getAmount());
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("赠送成功", maskIfAgent(vo));
    }

    @PostMapping("/{id}/check-in")
    @Operation(summary = "会员签到", description = "后台代签到；date 不传=当前时间，date 传入=指定日期（yyyy-MM-dd）")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "后台会员签到")
    public ApiResult<MemberDetailVo> checkIn(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id,
            @Schema(description = "签到日期（可选，yyyy-MM-dd）", example = "2026-04-02")
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> result = memberService.checkIn(id, date);
        if (result.isPresent() && !"CANCELLED".equals(result.get())) {
            return ApiResult.error(result.get());
        }
        String msg = "CANCELLED".equals(result.orElse(null)) ? "取消签到成功" : "签到成功";
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success(msg, maskIfAgent(vo));
    }

    @PostMapping("/{id}/login-allowed/toggle")
    @Operation(summary = "切换允许登录", description = "在 pending（不可登录）与 normal（可登录）之间切换；切至 pending 时踢下线该会员前台会话")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "切换会员允许登录状态")
    @RequireAgentPermission("member:login:toggle")
    public ApiResult<MemberDetailVo> toggleLoginAllowed(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.toggleLoginAllowed(id);
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("操作成功", maskIfAgent(vo));
    }

    @PostMapping("/{id}/withdraw-forbidden/toggle")
    @Operation(summary = "切换禁止提现", description = "在禁止/允许会员主动提现间切换；仅拦截前台提现，不影响后台加扣款")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "切换会员禁止提现状态")
    @RequireAgentPermission("member:withdraw:toggle")
    public ApiResult<MemberDetailVo> toggleWithdrawForbidden(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.toggleWithdrawForbidden(id);
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("操作成功", maskIfAgent(vo));
    }

    @PostMapping("/{id}/task-forbidden/toggle")
    @Operation(summary = "切换禁止任务", description = "在禁止/允许会员创建优化间切换；禁止后会员无法创建优化")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "切换会员禁止任务状态")
    @RequireAgentPermission("member:task:toggle")
    public ApiResult<MemberDetailVo> toggleTaskForbidden(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.toggleTaskForbidden(id);
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("操作成功", maskIfAgent(vo));
    }

    @PostMapping("/{id}/chain")
    @Operation(summary = "设置连单", description = "后台为指定会员设置连单槽位（1-3）及对应金额与版本")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "后台设置会员连单")
    public ApiResult<MemberDetailVo> updateChain(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id,
            @RequestBody MemberChainDto dto) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.adminUpdateChain(id, dto);
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("设置成功", maskIfAgent(vo));
    }

    @PutMapping("/{id}/combo-count")
    @Operation(summary = "修改组合次数", description = "后台修改指定会员的连单组合执行次数")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "后台修改会员组合次数")
    public ApiResult<MemberDetailVo> updateComboCount(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody MemberComboCountDto dto) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.adminUpdateComboCount(id, dto.getComboCount());
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("更新成功", maskIfAgent(vo));
    }

    @DeleteMapping("/{id}/chain")
    @Operation(summary = "取消连单", description = "清空会员全部连单槽位、金额、版本及组合次数")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "后台取消会员连单")
    public ApiResult<MemberDetailVo> cancelChain(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id) {
        if (memberService.getAccessibleById(id) == null) {
            return ApiResult.error("会员不存在");
        }
        Optional<String> err = memberService.adminCancelChain(id);
        if (err.isPresent()) {
            return ApiResult.error(err.get());
        }
        Member updated = memberService.getAccessibleById(id);
        MemberDetailVo vo = MemberConverter.INSTANCE.toDetailVo(updated);
        memberService.fillAgentUsername(vo);
        memberService.fillVipLevelDetail(vo);
        return ApiResult.success("取消成功", maskIfAgent(vo));
    }

    @GetMapping("/{id}/relations")
    @Operation(summary = "查询上下级关系", description = "查询指定会员的上下级关系列表，包含上级、自己和下级")
    @OperationLogAnnotation(module = "会员管理", type = "QUERY", description = "查询会员上下级关系")
    public ApiResult<List<MemberRelationVo>> getMemberRelations(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id) {
        Member member = memberService.getAccessibleById(id);
        if (member == null) {
            return ApiResult.error("会员不存在");
        }
        List<MemberRelationVo> relations = memberService.getMemberRelations(id);
        return ApiResult.success(relations);
    }

    @PostMapping("/{id}/task-progress/reset")
    @Operation(summary = "重置任务进度", description = "后台为指定会员重置任务进度（进度>0%时可重置，包括100%进度）")
    @OperationLogAnnotation(module = "会员管理", type = "UPDATE", description = "后台重置会员任务进度")
    public ApiResult<Void> resetMemberTaskProgress(
            @Schema(description = "会员ID", example = "1") @PathVariable("id") Long id) {
        Member member = memberService.getAccessibleById(id);
        if (member == null) {
            return ApiResult.error("会员不存在");
        }
        memberTaskService.resetTaskProgress(id);
        return ApiResult.success(null);
    }

    private MemberDetailVo maskIfAgent(MemberDetailVo vo) {
        if (vo != null && DataMaskingUtil.shouldMask()) {
            vo.setUsername(DataMaskingUtil.maskUsername(vo.getUsername()));
            vo.setMobile(DataMaskingUtil.maskMobile(vo.getMobile()));
        }
        return vo;
    }
}
