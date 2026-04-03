package com.centerser.backend.entity.member_recharge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录分页 VO
 */
@Data
@Schema(description = "充值记录分页VO")
public class MemberRechargePageVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "会员ID（对应列表「ID」列：用户ID）")
    private Long memberId;

    @Schema(description = "归属代理")
    private String agentUsername;

    @Schema(description = "用户（会员用户名）")
    private String memberUsername;

    @Schema(description = "手机号/联系方式（可为邮箱等）")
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
}
