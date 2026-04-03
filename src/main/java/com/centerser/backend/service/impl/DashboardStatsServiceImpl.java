package com.centerser.backend.service.impl;

import com.centerser.backend.entity.common.DashboardStatsVo;
import com.centerser.backend.mapper.MemberMapper;
import com.centerser.backend.mapper.MemberRechargeMapper;
import com.centerser.backend.mapper.MemberWithdrawalMapper;
import com.centerser.backend.mapper.ProductMapper;
import com.centerser.backend.service.DashboardStatsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class DashboardStatsServiceImpl implements DashboardStatsService {

    private final MemberMapper memberMapper;
    private final ProductMapper productMapper;
    private final MemberWithdrawalMapper memberWithdrawalMapper;
    private final MemberRechargeMapper memberRechargeMapper;

    public DashboardStatsServiceImpl(
            MemberMapper memberMapper,
            ProductMapper productMapper,
            MemberWithdrawalMapper memberWithdrawalMapper,
            MemberRechargeMapper memberRechargeMapper) {
        this.memberMapper = memberMapper;
        this.productMapper = productMapper;
        this.memberWithdrawalMapper = memberWithdrawalMapper;
        this.memberRechargeMapper = memberRechargeMapper;
    }

    @Override
    public DashboardStatsVo getTodayStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        long todayNewFormalMemberCount = memberMapper.countTodayNewFormalMembers(start, end);
        long productTotalCount = productMapper.countAllProducts();

        long todayWithdrawalMemberCount =
                memberWithdrawalMapper.countDistinctFormalMembersTodayWithdrew(start, end);
        BigDecimal todayWithdrawalAmount =
                memberWithdrawalMapper.sumFormalTodayWithdrawalAmount(start, end);

        long todayRechargeMemberCount =
                memberRechargeMapper.countDistinctFormalMembersTodayRecharged(start, end);
        BigDecimal todayRechargeAmount = memberRechargeMapper.sumFormalTodayRechargeAmount(start, end);

        return new DashboardStatsVo(
                todayNewFormalMemberCount,
                productTotalCount,
                todayWithdrawalMemberCount,
                todayWithdrawalAmount == null ? BigDecimal.ZERO : todayWithdrawalAmount,
                todayRechargeMemberCount,
                todayRechargeAmount == null ? BigDecimal.ZERO : todayRechargeAmount);
    }
}

