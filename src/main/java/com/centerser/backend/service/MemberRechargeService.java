package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member_recharge.MemberRecharge;
import com.centerser.backend.entity.member_recharge.vo.MemberRechargePageVo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员充值记录（查询）
 */
public interface MemberRechargeService extends IService<MemberRecharge> {

    Page<MemberRechargePageVo> pageRecharge(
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
            List<String> excludedTypes);
}
