package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.MemberRechargeAddressChangeRequestConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.constant.RedisCacheKeys;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member_recharge_address_change_request.MemberRechargeAddressChangeApplyResult;
import com.centerser.backend.entity.member_recharge_address_change_request.MemberRechargeAddressChangeRequest;
import com.centerser.backend.entity.member_recharge_address_change_request.dto.UpdateMemberRechargeAddressChangeRequestDto;
import com.centerser.backend.entity.member_recharge_address_change_request.vo.MemberRechargeAddressChangeRequestPageVo;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.mapper.MemberRechargeAddressChangeRequestMapper;
import com.centerser.backend.service.MemberRechargeAddressChangeRequestService;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.UserService;
import com.centerser.backend.utils.AgentScopeHelper;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MemberRechargeAddressChangeRequestServiceImpl
        extends ServiceImpl<MemberRechargeAddressChangeRequestMapper, MemberRechargeAddressChangeRequest>
        implements MemberRechargeAddressChangeRequestService {

    private final MemberService memberService;
    private final UserService userService;
    private final StringRedisTemplate stringRedisTemplate;

    public MemberRechargeAddressChangeRequestServiceImpl(
            MemberService memberService, UserService userService, StringRedisTemplate stringRedisTemplate) {
        this.memberService = memberService;
        this.userService = userService;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public long countAdminNetworkAndAddressBlank() {
        Long agentUserId = AgentScopeHelper.getAgentUserIdFilter();
        var query = this.lambdaQuery()
                .and(w -> w.isNull(MemberRechargeAddressChangeRequest::getAdminNetwork)
                        .or()
                        .eq(MemberRechargeAddressChangeRequest::getAdminNetwork, ""))
                .and(w -> w.isNull(MemberRechargeAddressChangeRequest::getAdminAddress)
                        .or()
                        .eq(MemberRechargeAddressChangeRequest::getAdminAddress, ""))
                .isNull(MemberRechargeAddressChangeRequest::getAdminReadAt);
        if (agentUserId != null) {
            query.eq(MemberRechargeAddressChangeRequest::getAgentUserId, agentUserId);
        }
        return query.count();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberRechargeAddressChangeApplyResult applyByMember(Long memberId, String applyNetwork) {
        // 检查上班状态
        String shiftFlag = stringRedisTemplate.opsForValue().get(RedisCacheKeys.MEMBER_WITHDRAW_GRAB_SHIFT_ON);
        if (!Boolean.parseBoolean(shiftFlag)) {
            return MemberRechargeAddressChangeApplyResult.fail("Recharge address change application is temporarily unavailable, please try again later");
        }

        Member member = memberService.getById(memberId);
        if (member == null) {
            return MemberRechargeAddressChangeApplyResult.fail("Member not found");
        }
        String network = StringUtils.trimToEmpty(applyNetwork);
        if (network.isEmpty()) {
            return MemberRechargeAddressChangeApplyResult.fail("Application network cannot be empty");
        }
        network = StringUtils.left(network, 64);

        LocalDateTime now = LocalDateTime.now();
        MemberRechargeAddressChangeRequest row = new MemberRechargeAddressChangeRequest();
        row.setAgentUserId(member.getAgentUserId());
        row.setMemberId(memberId);
        row.setApplyNetwork(network);
        row.setCreateAt(now);
        row.setUpdateAt(now);

        if (!this.save(row)) {
            return MemberRechargeAddressChangeApplyResult.fail("Request submission failed");
        }
        return MemberRechargeAddressChangeApplyResult.ok(row.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Page<MemberRechargeAddressChangeRequestPageVo> pageForAdmin(
            Long current,
            Long size,
            Long memberId,
            String keyword,
            String agentUsername,
            String applyNetwork,
            LocalDateTime createAtStart,
            LocalDateTime createAtEnd,
            boolean markRead) {
        List<Long> memberIdFilter = null;
        if (StringUtils.isNotBlank(keyword)) {
            String kw = keyword.trim();
            List<Member> ms =
                    memberService.list(
                            new QueryWrapper<Member>()
                                    .select("id")
                                    .and(w -> w.like("username", kw).or().like("mobile", kw)));
            memberIdFilter = ms.stream().map(Member::getId).distinct().collect(Collectors.toList());
            if (memberIdFilter.isEmpty()) {
                return new Page<>(new ArrayList<>(), current, size, 0L);
            }
        }

        if (memberId != null) {
            if (memberIdFilter != null && !memberIdFilter.contains(memberId)) {
                return new Page<>(new ArrayList<>(), current, size, 0L);
            }
        }

        List<Long> agentIdFilter = null;
        if (StringUtils.isNotBlank(agentUsername)) {
            String au = agentUsername.trim();
            List<User> users =
                    userService.list(
                            new QueryWrapper<User>().select("id").like("username", au));
            agentIdFilter = users.stream().map(User::getId).distinct().collect(Collectors.toList());
            if (agentIdFilter.isEmpty()) {
                return new Page<>(new ArrayList<>(), current, size, 0L);
            }
        }

        // 代理用户强制过滤为仅自己所属数据
        Long scopeAgentId = AgentScopeHelper.getAgentUserIdFilter();
        if (scopeAgentId != null) {
            agentIdFilter = List.of(scopeAgentId);
        }

        Page<MemberRechargeAddressChangeRequest> page = new Page<>(current, size);
        QueryWrapper<MemberRechargeAddressChangeRequest> q = new QueryWrapper<>();

        if (memberId != null) {
            q.eq("member_id", memberId);
        } else if (memberIdFilter != null) {
            q.in("member_id", memberIdFilter);
        }

        if (agentIdFilter != null) {
            q.in("agent_user_id", agentIdFilter);
        }

        q.like(StringUtils.isNotBlank(applyNetwork), "apply_network", StringUtils.trim(applyNetwork));
        q.ge(createAtStart != null, "create_at", createAtStart);
        q.le(createAtEnd != null, "create_at", createAtEnd);
        q.orderByDesc("create_at");

        Page<MemberRechargeAddressChangeRequest> result = this.page(page, q);
        List<MemberRechargeAddressChangeRequest> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, result.getTotal());
        }

        if (markRead) {
            List<Long> blankIds =
                    records.stream()
                            .filter(MemberRechargeAddressChangeRequestServiceImpl::isAdminNetworkAndAddressBlank)
                            .map(MemberRechargeAddressChangeRequest::getId)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
            if (!blankIds.isEmpty()) {
                LocalDateTime now = LocalDateTime.now();
                this.lambdaUpdate()
                        .in(MemberRechargeAddressChangeRequest::getId, blankIds)
                        .isNull(MemberRechargeAddressChangeRequest::getAdminReadAt)
                        .set(MemberRechargeAddressChangeRequest::getAdminReadAt, now)
                        .set(MemberRechargeAddressChangeRequest::getUpdateAt, now)
                        .update();
            }
        }

        Set<Long> mIds = new HashSet<>();
        Set<Long> aIds = new HashSet<>();
        for (MemberRechargeAddressChangeRequest r : records) {
            mIds.add(r.getMemberId());
            if (r.getAgentUserId() != null) {
                aIds.add(r.getAgentUserId());
            }
        }

        Map<Long, Member> memberMap = new HashMap<>();
        if (!mIds.isEmpty()) {
            memberMap =
                    memberService.listByIds(mIds).stream()
                            .filter(Objects::nonNull)
                            .collect(Collectors.toMap(Member::getId, m -> m, (a, b) -> a));
        }

        Map<Long, User> agentMap = new HashMap<>();
        if (!aIds.isEmpty()) {
            agentMap =
                    userService.listByIds(aIds).stream()
                            .filter(Objects::nonNull)
                            .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        }

        List<MemberRechargeAddressChangeRequestPageVo> voList =
                MemberRechargeAddressChangeRequestConverter.INSTANCE.toPageVoList(records);
        for (int i = 0; i < records.size(); i++) {
            MemberRechargeAddressChangeRequest row = records.get(i);
            MemberRechargeAddressChangeRequestPageVo vo = voList.get(i);
            Member m = memberMap.get(row.getMemberId());
            if (m != null) {
                vo.setMemberUsername(m.getUsername());
                vo.setContact(m.getMobile());
            }
            if (row.getAgentUserId() != null) {
                User agent = agentMap.get(row.getAgentUserId());
                if (agent != null) {
                    vo.setAgentUsername(agent.getUsername());
                }
            }
        }

        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAdminFields(Long id, UpdateMemberRechargeAddressChangeRequestDto dto) {
        MemberRechargeAddressChangeRequest existing = this.getById(id);
        if (existing == null) {
            return false;
        }
        Member member = memberService.getById(existing.getMemberId());
        if (member == null) {
            return false;
        }
        String adminNetwork = StringUtils.trimToNull(dto.getAdminNetwork());
        String adminAddress = StringUtils.trimToNull(dto.getAdminAddress());

        MemberRechargeAddressChangeRequest update = new MemberRechargeAddressChangeRequest();
        update.setId(id);
        update.setAdminNetwork(adminNetwork);
        update.setAdminAddress(adminAddress);
        boolean requestUpdated = this.updateById(update);
        if (!requestUpdated) {
            return false;
        }

        Member memberUpdate = new Member();
        memberUpdate.setId(member.getId());
        memberUpdate.setRechargeNetwork(adminNetwork);
        memberUpdate.setRechargeAddress(adminAddress);
        return memberService.updateById(memberUpdate);
    }

    /** 与 {@link #countAdminNetworkAndAddressBlank()} 条件一致：后台网络、地址均为空 */
    private static boolean isAdminNetworkAndAddressBlank(MemberRechargeAddressChangeRequest r) {
        if (r == null) {
            return false;
        }
        String n = r.getAdminNetwork();
        String a = r.getAdminAddress();
        boolean blankN = n == null || "".equals(n);
        boolean blankA = a == null || "".equals(a);
        return blankN && blankA;
    }
}
