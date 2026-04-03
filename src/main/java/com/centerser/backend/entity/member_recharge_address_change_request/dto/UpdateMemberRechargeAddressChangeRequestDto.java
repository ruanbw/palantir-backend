package com.centerser.backend.entity.member_recharge_address_change_request.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新充值地址变更申请DTO（仅后台字段）
 */
@Data
@Schema(description = "更新充值地址变更申请DTO")
public class UpdateMemberRechargeAddressChangeRequestDto {

    @NotNull(message = "ID不能为空")
    @Schema(description = "申请ID", example = "1")
    private Long id;

    @Size(max = 64, message = "后台网络长度不能超过64个字符")
    @Schema(description = "后台设置网络", example = "TRON")
    private String adminNetwork;

    @Size(max = 128, message = "后台地址长度不能超过128个字符")
    @Schema(description = "后台设置充值地址", example = "TJf...xx")
    private String adminAddress;
}
