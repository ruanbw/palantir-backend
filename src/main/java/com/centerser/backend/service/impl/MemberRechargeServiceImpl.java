package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.MemberRechargeConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member_recharge.MemberRecharge;
import com.centerser.backend.entity.member_recharge.vo.MemberRechargePageVo;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.mapper.MemberMapper;
import com.centerser.backend.mapper.MemberRechargeMapper;
import com.centerser.backend.mapper.UserMapper;
import com.centerser.backend.service.MemberRechargeService;
import com.centerser.backend.utils.DataMaskingUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.centerser.backend.utils.AgentScopeHelper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MemberRechargeServiceImpl extends ServiceImpl<MemberRechargeMapper, MemberRecharge>
        implements MemberRechargeService {

    private final MemberMapper memberMapper;
    private final UserMapper userMapper;

    public MemberRechargeServiceImpl(MemberMapper memberMapper, UserMapper userMapper) {
        this.memberMapper = memberMapper;
        this.userMapper = userMapper;
    }

    @Override
    public Page<MemberRechargePageVo> pageRecharge(
            Long current,
            Long size,
            Long memberId,
            String keyword,
            String agentUsername,
            String rechargeType,
            LocalDateTime rechargeAtStart,
            LocalDateTime rechargeAtEnd,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            List<String> excludedTypes) {
        Page<MemberRecharge> page = new Page<>(current, size);
        QueryWrapper<MemberRecharge> q = new QueryWrapper<>();
        q.eq(memberId != null, "member_id", memberId);
        if (StringUtils.isNotBlank(keyword)) {
            String kw = keyword.trim();
            q.and(w -> w.like("member_username", kw).or().like("contact", kw));
        }
        q.like(StringUtils.isNotBlank(agentUsername), "agent_username", agentUsername);
        q.eq(StringUtils.isNotBlank(rechargeType), "recharge_type", rechargeType);
        q.ge(rechargeAtStart != null, "recharge_at", rechargeAtStart);
        q.le(rechargeAtEnd != null, "recharge_at", rechargeAtEnd);
        q.ge(minAmount != null, "amount", minAmount);
        q.le(maxAmount != null, "amount", maxAmount);
        if (excludedTypes != null && !excludedTypes.isEmpty()) {
            q.notIn("recharge_type", excludedTypes);
        }
        q.orderByDesc("recharge_at");

        // 代理数据范围过滤
        String agentUsernameFilter = AgentScopeHelper.getAgentUsernameFilter();
        q.eq(StringUtils.isNotBlank(agentUsernameFilter), "agent_username", agentUsernameFilter);

        Page<MemberRecharge> result = this.page(page, q);
        List<MemberRecharge> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }
        List<MemberRechargePageVo> voList = MemberRechargeConverter.INSTANCE.toPageVoList(records);

        // 回填归属代理：从会员的 agentUserId 查出代理用户名
        Set<Long> memberIds = records.stream()
                .map(MemberRecharge::getMemberId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (!memberIds.isEmpty()) {
            List<Member> members = memberMapper.selectBatchIds(memberIds);
            Map<Long, Long> memberToAgent = members.stream()
                    .filter(m -> m.getAgentUserId() != null)
                    .collect(Collectors.toMap(Member::getId, Member::getAgentUserId));
            Set<Long> agentUserIds = new java.util.HashSet<>(memberToAgent.values());
            if (!agentUserIds.isEmpty()) {
                List<User> agents = userMapper.selectBatchIds(agentUserIds);
                Map<Long, String> agentUserToName = agents.stream()
                        .collect(Collectors.toMap(User::getId, User::getUsername));
                for (MemberRechargePageVo vo : voList) {
                    if (StringUtils.isBlank(vo.getAgentUsername())) {
                        Long agentId = memberToAgent.get(vo.getMemberId());
                        if (agentId != null) {
                            vo.setAgentUsername(agentUserToName.get(agentId));
                        }
                    }
                }
            }
        }

        // 代理用户数据脱敏
        if (DataMaskingUtil.shouldMask()) {
            for (MemberRechargePageVo vo : voList) {
                vo.setMemberUsername(DataMaskingUtil.maskUsername(vo.getMemberUsername()));
                vo.setContact(DataMaskingUtil.maskMobile(vo.getContact()));
            }
        }

        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }
}
