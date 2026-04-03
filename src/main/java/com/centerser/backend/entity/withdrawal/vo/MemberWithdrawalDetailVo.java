package com.centerser.backend.entity.withdrawal.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现记录详情 VO
 */
@Data
@Schema(description = "提现记录详情VO")
public class MemberWithdrawalDetailVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "会员ID")
    private Long memberId;

    @Schema(description = "归属代理")
    private String agentUsername;

    @Schema(description = "会员用户名")
    private String memberUsername;

    @Schema(description = "联系方式（手机号/邮箱等）")
    private String contact;

    @Schema(description = "提现网络")
    private String withdrawNetwork;

    @Schema(description = "提现币种")
    private String withdrawCurrency;

    @Schema(description = "提现地址")
    private String withdrawAddress;

    @Schema(description = "提现Hash")
    private String withdrawHash;

    @Schema(description = "提现金额")
    private BigDecimal amount;

    @Schema(description = "提现类型")
    private String withdrawType;

    @Schema(description = "状态（pending/approved/rejected）")
    private String status;

    @Schema(description = "提现时间")
    private LocalDateTime withdrawAt;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}

