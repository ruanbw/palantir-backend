package com.centerser.backend.entity.member_recharge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录详情 VO
 */
@Data
@Schema(description = "充值记录详情VO")
public class MemberRechargeDetailVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "会员ID")
    private Long memberId;

    @Schema(description = "归属代理")
    private String agentUsername;

    @Schema(description = "会员用户名")
    private String memberUsername;

    @Schema(description = "联系方式")
    private String contact;

    @Schema(description = "充值金额")
    private BigDecimal amount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "充值类型")
    private String rechargeType;

    @Schema(description = "充值时间")
    private LocalDateTime rechargeAt;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
