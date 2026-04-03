package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 后台赠送会员余额
 */
@Data
@Schema(description = "后台赠送余额：仅允许正数")
public class MemberGiftBalanceDto {

    @NotNull(message = "赠送金额不能为空")
    @Positive(message = "赠送金额必须为正数")
    @Schema(description = "赠送金额（正数）", example = "100.00")
    private BigDecimal amount;
}
