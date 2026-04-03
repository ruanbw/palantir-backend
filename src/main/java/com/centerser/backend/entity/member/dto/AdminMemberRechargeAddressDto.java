package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台为会员设置充值网络与地址
 */
@Data
@Schema(description = "后台设置会员充值地址DTO")
public class AdminMemberRechargeAddressDto {

    @NotBlank(message = "充值网络不能为空")
    @Size(max = 64, message = "充值网络长度不能超过64个字符")
    @Schema(description = "充值网络")
    private String rechargeNetwork;

    @NotBlank(message = "充值地址不能为空")
    @Size(max = 512, message = "充值地址长度不能超过512个字符")
    @Schema(description = "充值地址")
    private String rechargeAddress;
}
