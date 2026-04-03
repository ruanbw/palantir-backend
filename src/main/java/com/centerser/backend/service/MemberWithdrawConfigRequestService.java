package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member_withdraw_config_request.MemberWithdrawConfigRequest;
import com.centerser.backend.entity.member_withdraw_config_request.vo.MemberWithdrawConfigRequestPageVo;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 会员提现钱包设置申请
 */
public interface MemberWithdrawConfigRequestService extends IService<MemberWithdrawConfigRequest> {

    /**
     * 会员提交提现钱包设置申请
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> applyByMember(Long memberId, String applyNetwork, String applyCurrency, String applyAddress);

    /**
     * 后台分页查询
     */
    Page<MemberWithdrawConfigRequestPageVo> pageForAdmin(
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
            boolean markRead);

    /**
     * 审核通过
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> approveById(Long id);

    /**
     * 审核拒绝
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> rejectById(Long id);

    /**
     * 待审核数量
     */
    long countPending();

    /**
     * 当前会员待审核数量
     */
    long countPendingByMember(Long memberId);

    /**
     * 当前会员最新待审核申请
     */
    MemberWithdrawConfigRequest getLatestPendingByMember(Long memberId);
}
