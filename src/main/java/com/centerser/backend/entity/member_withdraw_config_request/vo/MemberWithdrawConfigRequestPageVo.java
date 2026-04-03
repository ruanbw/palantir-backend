package com.centerser.backend.entity.member_withdraw_config_request.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 提现钱包设置申请分页 VO
 */
@Data
@Schema(description = "提现钱包设置申请分页 VO")
public class MemberWithdrawConfigRequestPageVo {

    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "会员ID")
    private Long memberId;

    @Schema(description = "归属代理")
    private String agentUsername;

    @Schema(description = "会员用户名")
    private String memberUsername;

    @Schema(description = "手机号")
    private String contact;

    @Schema(description = "申请提现网络")
    private String applyNetwork;

    @Schema(description = "申请提现币种")
    private String applyCurrency;

    @Schema(description = "申请提现地址")
    private String applyAddress;

    @Schema(description = "状态：pending / approved / rejected")
    private String status;

    @Schema(description = "审核时间")
    private LocalDateTime reviewAt;

    @Schema(description = "申请时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
