package com.centerser.backend.entity.member_recharge;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员充值记录
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_recharge")
public class MemberRecharge extends BaseEntity {

    private Long memberId;

    private String agentUsername;

    private String memberUsername;

    private String contact;

    private BigDecimal amount;

    private String currency;

    private String rechargeType;

    private LocalDateTime rechargeAt;
}
