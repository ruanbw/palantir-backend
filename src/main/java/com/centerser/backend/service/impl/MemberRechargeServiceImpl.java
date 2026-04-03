package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.MemberRechargeConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member_recharge.MemberRecharge;
import com.centerser.backend.entity.member_recharge.vo.MemberRechargePageVo;
import com.centerser.backend.mapper.MemberRechargeMapper;
import com.centerser.backend.service.MemberRechargeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MemberRechargeServiceImpl extends ServiceImpl<MemberRechargeMapper, MemberRecharge>
        implements MemberRechargeService {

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
            BigDecimal maxAmount) {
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
        q.orderByDesc("recharge_at");

        Page<MemberRecharge> result = this.page(page, q);
        List<MemberRecharge> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }
        List<MemberRechargePageVo> voList = MemberRechargeConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }
}
