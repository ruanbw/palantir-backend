package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.MemberWithdrawalConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.withdrawal.MemberWithdrawal;
import com.centerser.backend.entity.withdrawal.vo.MemberWithdrawalPageVo;
import com.centerser.backend.mapper.MemberMapper;
import com.centerser.backend.mapper.MemberWithdrawalMapper;
import com.centerser.backend.service.MemberWithdrawalService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberWithdrawalServiceImpl extends ServiceImpl<MemberWithdrawalMapper, MemberWithdrawal>
        implements MemberWithdrawalService {

    private final MemberMapper memberMapper;

    public MemberWithdrawalServiceImpl(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Page<MemberWithdrawalPageVo> pageWithdrawal(
            Long current,
            Long size,
            Long memberId,
            Long id,
            String memberUsername,
            String mobile,
            String walletAddress,
            String status,
            LocalDateTime withdrawAtStart,
            LocalDateTime withdrawAtEnd,
            boolean markRead) {
        Page<MemberWithdrawal> page = new Page<>(current, size);
        QueryWrapper<MemberWithdrawal> q = new QueryWrapper<>();

        q.eq(memberId != null, "member_id", memberId);
        q.eq(id != null, "id", id);
        q.like(StringUtils.isNotBlank(memberUsername), "member_username", StringUtils.trim(memberUsername));
        q.like(StringUtils.isNotBlank(mobile), "contact", StringUtils.trim(mobile));
        q.like(StringUtils.isNotBlank(walletAddress), "withdraw_address", StringUtils.trim(walletAddress));
        q.eq(StringUtils.isNotBlank(status), "status", StringUtils.trim(status));
        q.ge(withdrawAtStart != null, "withdraw_at", withdrawAtStart);
        q.le(withdrawAtEnd != null, "withdraw_at", withdrawAtEnd);
        q.orderByDesc("withdraw_at");

        Page<MemberWithdrawal> result = this.page(page, q);
        List<MemberWithdrawal> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }
        if (markRead) {
            List<Long> pendingIds =
                    records.stream()
                            .filter(
                                    r ->
                                            "pending"
                                                    .equalsIgnoreCase(
                                                            StringUtils.trimToEmpty(r.getStatus())))
                            .map(MemberWithdrawal::getId)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
            if (!pendingIds.isEmpty()) {
                LocalDateTime now = LocalDateTime.now();
                this.lambdaUpdate()
                        .in(MemberWithdrawal::getId, pendingIds)
                        .eq(MemberWithdrawal::getStatus, "pending")
                        .isNull(MemberWithdrawal::getAdminReadAt)
                        .set(MemberWithdrawal::getAdminReadAt, now)
                        .set(MemberWithdrawal::getUpdateAt, now)
                        .update();
            }
        }
        List<MemberWithdrawalPageVo> voList = MemberWithdrawalConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveById(Long id) {
        if (id == null) {
            return false;
        }
        MemberWithdrawal existing = this.getById(id);
        if (existing == null) {
            return false;
        }
        if (!"pending".equalsIgnoreCase(StringUtils.trimToEmpty(existing.getStatus()))) {
            return false;
        }
        if (existing.getMemberId() == null || existing.getAmount() == null) {
            return false;
        }
        if (existing.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();

        boolean statusOk =
                this.lambdaUpdate()
                        .eq(MemberWithdrawal::getId, id)
                        .eq(MemberWithdrawal::getStatus, "pending")
                        .set(MemberWithdrawal::getStatus, "approved")
                        .set(MemberWithdrawal::getUpdateAt, now)
                        .update();
        if (!statusOk) {
            return false;
        }

        // 审核通过：冻结余额扣减，累计提现统计
        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.eq(Member::getId, existing.getMemberId());
        uw.ge(Member::getFrozenAmount, existing.getAmount());
        uw.setSql("frozen_amount = frozen_amount - " + existing.getAmount().toPlainString());
        uw.setSql("withdrawal_amount = withdrawal_amount + " + existing.getAmount().toPlainString());
        uw.setSql("number_withdrawals = number_withdrawals + 1");
        uw.set(Member::getUpdateAt, now);
        return memberMapper.update(null, uw) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectById(Long id) {
        if (id == null) {
            return false;
        }
        MemberWithdrawal existing = this.getById(id);
        if (existing == null) {
            return false;
        }
        if (!"pending".equalsIgnoreCase(StringUtils.trimToEmpty(existing.getStatus()))) {
            return false;
        }
        if (existing.getMemberId() == null || existing.getAmount() == null) {
            return false;
        }
        if (existing.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();

        boolean statusOk =
                this.lambdaUpdate()
                        .eq(MemberWithdrawal::getId, id)
                        .eq(MemberWithdrawal::getStatus, "pending")
                        .set(MemberWithdrawal::getStatus, "rejected")
                        .set(MemberWithdrawal::getUpdateAt, now)
                        .update();
        if (!statusOk) {
            return false;
        }

        // 审核拒绝：冻结余额按原扣除比例退回（兼容旧数据：无明细则全部退回可用余额）
        BigDecimal refundCommission = existing.getCommissionDeducted() != null ? existing.getCommissionDeducted() : BigDecimal.ZERO;
        BigDecimal refundDownline = existing.getDownlineCommissionDeducted() != null ? existing.getDownlineCommissionDeducted() : BigDecimal.ZERO;
        BigDecimal refundBalance = existing.getBalanceDeducted() != null ? existing.getBalanceDeducted() : existing.getAmount();
        if (existing.getCommissionDeducted() == null && existing.getBalanceDeducted() == null && existing.getDownlineCommissionDeducted() == null) {
            refundBalance = existing.getAmount();
            refundCommission = BigDecimal.ZERO;
            refundDownline = BigDecimal.ZERO;
        }

        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.eq(Member::getId, existing.getMemberId());
        uw.ge(Member::getFrozenAmount, existing.getAmount());
        uw.setSql("frozen_amount = frozen_amount - " + existing.getAmount().toPlainString());
        if (refundCommission.compareTo(BigDecimal.ZERO) > 0) {
            uw.setSql("task_commission = task_commission + " + refundCommission.toPlainString());
        }
        if (refundDownline.compareTo(BigDecimal.ZERO) > 0) {
            uw.setSql("downline_commission = downline_commission + " + refundDownline.toPlainString());
        }
        if (refundBalance.compareTo(BigDecimal.ZERO) > 0) {
            uw.setSql("available_balance = available_balance + " + refundBalance.toPlainString());
        }
        uw.set(Member::getUpdateAt, now);
        return memberMapper.update(null, uw) > 0;
    }

    @Override
    public long countPending() {
        return this.lambdaQuery()
                .eq(MemberWithdrawal::getStatus, "pending")
                .isNull(MemberWithdrawal::getAdminReadAt)
                .count();
    }
}

