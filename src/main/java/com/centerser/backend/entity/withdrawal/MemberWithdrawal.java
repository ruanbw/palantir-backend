package com.centerser.backend.entity.withdrawal;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员提现记录
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_withdrawal")
public class MemberWithdrawal extends BaseEntity {

    private Long memberId;

    private String agentUsername;

    private String memberUsername;

    /**
     * 联系方式（手机号、邮箱等）
     */
    private String contact;

    /**
     * 提现网络（如 BTC、ERC-20）
     */
    private String withdrawNetwork;

    /**
     * 提现币种（如 BTC、USDT）
     */
    private String withdrawCurrency;

    /**
     * 提现地址
     */
    private String withdrawAddress;

    /**
     * 提现Hash（链上交易hash）
     */
    private String withdrawHash;

    /**
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 提现类型（如：用户提现、后台加款）
     */
    private String withdrawType;

    /**
     * 状态（pending/approved/rejected）
     */
    private String status;

    /**
     * 提现时间
     */
    private LocalDateTime withdrawAt;

    /**
     * 后台已读时间（待办徽标：pending 且未读计入）
     */
    private LocalDateTime adminReadAt;

    /**
     * 实际从任务佣金中扣除的金额
     */
    private BigDecimal commissionDeducted;

    /**
     * 实际从可用余额中扣除的金额
     */
    private BigDecimal balanceDeducted;

    /**
     * 实际从下级佣金中扣除的金额
     */
    private BigDecimal downlineCommissionDeducted;
}

