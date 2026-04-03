package com.centerser.backend.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员相关待处理事项统计（后台）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "会员待处理事项统计")
public class MemberPendingStatsVo {

    @Schema(description = "待审核提现记录条数（status = pending）")
    private long pendingWithdrawalCount;

    @Schema(description = "待填写后台充值网络与充值地址的变更申请条数（admin_network、admin_address 均为空）")
    private long pendingRechargeAddressChangeFillCount;

    @Schema(description = "待审核提现钱包设置申请条数（status = pending）")
    private long pendingWithdrawConfigRequestCount;
}
