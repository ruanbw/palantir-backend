package com.centerser.backend.entity.member_recharge_address_change_request.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 会员提交充值地址变更申请（仅前台申请网络）
 */
@Data
@Schema(description = "充值地址变更申请（会员端）")
public class ApplyRechargeAddressChangeDto {

    @NotBlank(message = "申请网络不能为空")
    @Size(max = 64, message = "申请网络长度不能超过64")
    @Schema(description = "前台申请网络")
    private String applyNetwork;
}
