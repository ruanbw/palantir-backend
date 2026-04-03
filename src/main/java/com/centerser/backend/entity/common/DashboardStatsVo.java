package com.centerser.backend.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 后台首页统计信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "后台首页统计信息")
public class DashboardStatsVo {

    @Schema(description = "今日正式新增用户数（formal）")
    private long todayNewFormalMemberCount;

    @Schema(description = "商品总数")
    private long productTotalCount;

    @Schema(description = "今日新增提现人数（distinct member_id，formal）")
    private long todayWithdrawalMemberCount;

    @Schema(description = "今日新增提现金额（sum amount，formal）")
    private BigDecimal todayWithdrawalAmount;

    @Schema(description = "今日新增充值人数（distinct member_id，formal）")
    private long todayRechargeMemberCount;

    @Schema(description = "今日新增充值金额（sum amount，formal）")
    private BigDecimal todayRechargeAmount;
}

