package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.withdrawal.MemberWithdrawal;
import com.centerser.backend.entity.withdrawal.vo.MemberWithdrawalPageVo;

import java.time.LocalDateTime;

/**
 * 会员提现记录（查询）
 */
public interface MemberWithdrawalService extends IService<MemberWithdrawal> {

    Page<MemberWithdrawalPageVo> pageWithdrawal(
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
            boolean markRead);

    /**
     * 提现记录审核通过（仅 pending -> approved）
     */
    boolean approveById(Long id);

    /**
     * 提现记录审核拒绝（仅 pending -> rejected）
     */
    boolean rejectById(Long id);

    /**
     * 待审核提现记录数量（status = pending）
     */
    long countPending();
}

