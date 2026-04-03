package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 后台会员余额加扣款
 */
@Data
@Schema(description = "后台会员余额加扣款：正数为充值，负数为扣款")
public class MemberBalanceAdjustDto {

    @NotNull(message = "变动金额不能为空")
    @Schema(description = "变动金额：正数为后台充值，负数为后台扣款", example = "100.00")
    private BigDecimal amount;
}
