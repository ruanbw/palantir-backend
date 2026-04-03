package com.centerser.backend.entity.member_recharge_address_change_request.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 充值地址变更申请分页 VO
 */
@Data
@Schema(description = "充值地址变更申请分页VO")
public class MemberRechargeAddressChangeRequestPageVo {

    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "会员ID")
    private Long memberId;

    @Schema(description = "归属代理（系统用户登录名）")
    private String agentUsername;

    @Schema(description = "会员用户名")
    private String memberUsername;

    @Schema(description = "会员联系方式（手机号等）")
    private String contact;

    @Schema(description = "前台申请网络")
    private String applyNetwork;

    @Schema(description = "后台设置网络")
    private String adminNetwork;

    @Schema(description = "后台设置充值地址")
    private String adminAddress;

    @Schema(description = "申请时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
