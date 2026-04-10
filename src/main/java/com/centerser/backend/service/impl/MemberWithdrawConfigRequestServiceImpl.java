package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.constant.RedisCacheKeys;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member_withdraw_config_request.MemberWithdrawConfigRequest;
import com.centerser.backend.entity.member_withdraw_config_request.vo.MemberWithdrawConfigRequestPageVo;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.mapper.MemberWithdrawConfigRequestMapper;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.MemberWithdrawConfigRequestService;
import com.centerser.backend.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MemberWithdrawConfigRequestServiceImpl
        extends ServiceImpl<MemberWithdrawConfigRequestMapper, MemberWithdrawConfigRequest>
        implements MemberWithdrawConfigRequestService {

    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_APPROVED = "approved";
    private static final String STATUS_REJECTED = "rejected";

    private final MemberService memberService;
    private final UserService userService;
    private final StringRedisTemplate stringRedisTemplate;

    public MemberWithdrawConfigRequestServiceImpl(MemberService memberService, UserService userService, StringRedisTemplate stringRedisTemplate) {
        this.memberService = memberService;
        this.userService = userService;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> applyByMember(Long memberId, String applyNetwork, String applyCurrency, String applyAddress) {
        // 检查上班状态
        String shiftFlag = stringRedisTemplate.opsForValue().get(RedisCacheKeys.MEMBER_WITHDRAW_GRAB_SHIFT_ON);
        if (!Boolean.parseBoolean(shiftFlag)) {
            return Optional.of("暂时无法申请提现钱包设置，请稍后再试");
        }

        if (memberId == null) {
            return Optional.of("参数无效");
        }
        Member member = memberService.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }
        if (hasCompletedWithdrawConfig(member)) {
            return Optional.of("提现钱包已设置，无需重复申请");
        }
        if (countPendingByMember(memberId) > 0) {
            return Optional.of("已有待审核的钱包设置申请，请勿重复提交");
        }

        String network = StringUtils.trimToEmpty(applyNetwork);
        String currency = StringUtils.trimToEmpty(applyCurrency);
        String address = StringUtils.trimToEmpty(applyAddress);
        if (network.isEmpty() || currency.isEmpty() || address.isEmpty()) {
            return Optional.of("提现网络、提现币种和提现地址不能为空");
        }
        if (StringUtils.containsWhitespace(address)) {
            return Optional.of("提现地址格式不正确");
        }

        LocalDateTime now = LocalDateTime.now();
        MemberWithdrawConfigRequest row = new MemberWithdrawConfigRequest();
        row.setAgentUserId(member.getAgentUserId());
        row.setMemberId(memberId);
        row.setApplyNetwork(StringUtils.left(network, 64));
        row.setApplyCurrency(StringUtils.left(currency, 32));
        row.setApplyAddress(StringUtils.left(address, 128));
        row.setStatus(STATUS_PENDING);
        row.setCreateAt(now);
        row.setUpdateAt(now);
        return this.save(row) ? Optional.empty() : Optional.of("申请提交失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Page<MemberWithdrawConfigRequestPageVo> pageForAdmin(
            Long current,
            Long size,
            Long memberId,
            String keyword,
            String agentUsername,
            String applyNetwork,
            String applyCurrency,
            String status,
            LocalDateTime createAtStart,
            LocalDateTime createAtEnd,
            boolean markRead) {
        List<Long> memberIdFilter = null;
        if (StringUtils.isNotBlank(keyword)) {
            String kw = keyword.trim();
            List<Member> members =
                    memberService.list(
                            new QueryWrapper<Member>()
                                    .select("id")
                                    .and(w -> w.like("username", kw).or().like("mobile", kw)));
            memberIdFilter = members.stream().map(Member::getId).distinct().collect(Collectors.toList());
            if (memberIdFilter.isEmpty()) {
                return new Page<>(new ArrayList<>(), current, size, 0L);
            }
        }

        if (memberId != null && memberIdFilter != null && !memberIdFilter.contains(memberId)) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }

        List<Long> agentIdFilter = null;
        if (StringUtils.isNotBlank(agentUsername)) {
            List<User> users =
                    userService.list(
                            new QueryWrapper<User>().select("id").like("username", agentUsername.trim()));
            agentIdFilter = users.stream().map(User::getId).distinct().collect(Collectors.toList());
            if (agentIdFilter.isEmpty()) {
                return new Page<>(new ArrayList<>(), current, size, 0L);
            }
        }

        Page<MemberWithdrawConfigRequest> page = new Page<>(current, size);
        QueryWrapper<MemberWithdrawConfigRequest> q = new QueryWrapper<>();
        if (memberId != null) {
            q.eq("member_id", memberId);
        } else if (memberIdFilter != null) {
            q.in("member_id", memberIdFilter);
        }
        if (agentIdFilter != null) {
            q.in("agent_user_id", agentIdFilter);
        }
        q.like(StringUtils.isNotBlank(applyNetwork), "apply_network", StringUtils.trim(applyNetwork));
        q.like(StringUtils.isNotBlank(applyCurrency), "apply_currency", StringUtils.trim(applyCurrency));
        q.eq(StringUtils.isNotBlank(status), "status", StringUtils.trim(status));
        q.ge(createAtStart != null, "create_at", createAtStart);
        q.le(createAtEnd != null, "create_at", createAtEnd);
        q.orderByDesc("create_at");

        Page<MemberWithdrawConfigRequest> result = this.page(page, q);
        List<MemberWithdrawConfigRequest> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, result.getTotal());
        }

        if (markRead) {
            List<Long> pendingIds =
                    records.stream()
                            .filter(
                                    row ->
                                            STATUS_PENDING.equalsIgnoreCase(
                                                    StringUtils.trimToEmpty(row.getStatus())))
                            .map(MemberWithdrawConfigRequest::getId)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
            if (!pendingIds.isEmpty()) {
                LocalDateTime now = LocalDateTime.now();
                this.lambdaUpdate()
                        .in(MemberWithdrawConfigRequest::getId, pendingIds)
                        .eq(MemberWithdrawConfigRequest::getStatus, STATUS_PENDING)
                        .isNull(MemberWithdrawConfigRequest::getAdminReadAt)
                        .set(MemberWithdrawConfigRequest::getAdminReadAt, now)
                        .set(MemberWithdrawConfigRequest::getUpdateAt, now)
                        .update();
            }
        }

        Set<Long> memberIds = new HashSet<>();
        Set<Long> agentIds = new HashSet<>();
        for (MemberWithdrawConfigRequest row : records) {
            memberIds.add(row.getMemberId());
            if (row.getAgentUserId() != null) {
                agentIds.add(row.getAgentUserId());
            }
        }

        Map<Long, Member> memberMap = new HashMap<>();
        if (!memberIds.isEmpty()) {
            memberMap =
                    memberService.listByIds(memberIds).stream()
                            .filter(Objects::nonNull)
                            .collect(Collectors.toMap(Member::getId, m -> m, (a, b) -> a));
        }

        Map<Long, User> agentMap = new HashMap<>();
        if (!agentIds.isEmpty()) {
            agentMap =
                    userService.listByIds(agentIds).stream()
                            .filter(Objects::nonNull)
                            .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        }

        List<MemberWithdrawConfigRequestPageVo> voList = new ArrayList<>(records.size());
        for (MemberWithdrawConfigRequest row : records) {
            MemberWithdrawConfigRequestPageVo vo = new MemberWithdrawConfigRequestPageVo();
            vo.setId(row.getId());
            vo.setMemberId(row.getMemberId());
            vo.setApplyNetwork(row.getApplyNetwork());
            vo.setApplyCurrency(row.getApplyCurrency());
            vo.setApplyAddress(row.getApplyAddress());
            vo.setStatus(row.getStatus());
            vo.setReviewAt(row.getReviewAt());
            vo.setCreateAt(row.getCreateAt());
            vo.setUpdateAt(row.getUpdateAt());

            Member member = memberMap.get(row.getMemberId());
            if (member != null) {
                vo.setMemberUsername(member.getUsername());
                vo.setContact(member.getMobile());
            }
            if (row.getAgentUserId() != null) {
                User agent = agentMap.get(row.getAgentUserId());
                if (agent != null) {
                    vo.setAgentUsername(agent.getUsername());
                }
            }
            voList.add(vo);
        }
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> approveById(Long id) {
        if (id == null) {
            return Optional.of("参数无效");
        }
        MemberWithdrawConfigRequest existing = this.getById(id);
        if (existing == null) {
            return Optional.of("申请记录不存在");
        }
        if (!STATUS_PENDING.equalsIgnoreCase(StringUtils.trimToEmpty(existing.getStatus()))) {
            return Optional.of("仅待审核申请可通过");
        }
        Member member = memberService.getById(existing.getMemberId());
        if (member == null) {
            return Optional.of("会员不存在");
        }
        if (hasCompletedWithdrawConfig(member)) {
            return Optional.of("会员已存在提现钱包配置，请先确认后再处理");
        }

        LocalDateTime now = LocalDateTime.now();
        MemberWithdrawConfigRequest update = new MemberWithdrawConfigRequest();
        update.setId(id);
        update.setStatus(STATUS_APPROVED);
        update.setReviewAt(now);
        update.setUpdateAt(now);
        if (!this.updateById(update)) {
            return Optional.of("审核失败");
        }

        Member patch = new Member();
        patch.setId(member.getId());
        patch.setWithdrawNetwork(existing.getApplyNetwork());
        patch.setWithdrawCurrency(existing.getApplyCurrency());
        patch.setWithdrawAddress(existing.getApplyAddress());
        patch.setUpdateAt(now);
        return memberService.updateById(patch) ? Optional.empty() : Optional.of("写入会员提现钱包失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> rejectById(Long id) {
        if (id == null) {
            return Optional.of("参数无效");
        }
        MemberWithdrawConfigRequest existing = this.getById(id);
        if (existing == null) {
            return Optional.of("申请记录不存在");
        }
        if (!STATUS_PENDING.equalsIgnoreCase(StringUtils.trimToEmpty(existing.getStatus()))) {
            return Optional.of("仅待审核申请可拒绝");
        }

        MemberWithdrawConfigRequest update = new MemberWithdrawConfigRequest();
        update.setId(id);
        update.setStatus(STATUS_REJECTED);
        update.setReviewAt(LocalDateTime.now());
        update.setUpdateAt(LocalDateTime.now());
        return this.updateById(update) ? Optional.empty() : Optional.of("审核失败");
    }

    @Override
    public long countPending() {
        return this.lambdaQuery()
                .eq(MemberWithdrawConfigRequest::getStatus, STATUS_PENDING)
                .isNull(MemberWithdrawConfigRequest::getAdminReadAt)
                .count();
    }

    @Override
    public long countPendingByMember(Long memberId) {
        if (memberId == null) {
            return 0L;
        }
        return this.lambdaQuery()
                .eq(MemberWithdrawConfigRequest::getMemberId, memberId)
                .eq(MemberWithdrawConfigRequest::getStatus, STATUS_PENDING)
                .count();
    }

    @Override
    public MemberWithdrawConfigRequest getLatestPendingByMember(Long memberId) {
        if (memberId == null) {
            return null;
        }
        return this.lambdaQuery()
                .eq(MemberWithdrawConfigRequest::getMemberId, memberId)
                .eq(MemberWithdrawConfigRequest::getStatus, STATUS_PENDING)
                .orderByDesc(MemberWithdrawConfigRequest::getCreateAt)
                .last("limit 1")
                .one();
    }

    private boolean hasCompletedWithdrawConfig(Member member) {
        if (member == null) {
            return false;
        }
        return StringUtils.isNotBlank(member.getWithdrawNetwork())
                && StringUtils.isNotBlank(member.getWithdrawCurrency())
                && StringUtils.isNotBlank(member.getWithdrawAddress());
    }
}
