package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 会员端更新提现配置 DTO
 */
@Data
@Schema(description = "会员端更新提现配置DTO")
public class UpdateWithdrawConfigDto {

    @NotBlank(message = "提现网络不能为空")
    @Size(max = 64, message = "提现网络长度不能超过64个字符")
    @Schema(description = "提现网络")
    private String withdrawNetwork;

    @NotBlank(message = "提现币种不能为空")
    @Size(max = 32, message = "提现币种长度不能超过32个字符")
    @Schema(description = "提现币种")
    private String withdrawCurrency;

    @NotBlank(message = "提现地址不能为空")
    @Size(max = 128, message = "提现地址长度不能超过128个字符")
    @Schema(description = "提现地址")
    private String withdrawAddress;
}
