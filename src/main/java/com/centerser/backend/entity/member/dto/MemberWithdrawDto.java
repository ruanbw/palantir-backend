package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员发起提现 DTO
 */
@Data
@Schema(description = "会员提现DTO")
public class MemberWithdrawDto {

    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "0.01", inclusive = true, message = "提现金额必须大于0")
    @Schema(description = "提现金额", example = "100.00")
    private BigDecimal amount;

    @NotBlank(message = "交易密码不能为空")
    @Schema(description = "交易密码", example = "123456")
    private String tradePassword;
}
