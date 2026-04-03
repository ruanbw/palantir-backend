package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 修改交易密码 DTO（会员端）
 */
@Data
@Schema(description = "修改交易密码DTO")
public class ChangeTradePasswordDto {

    @Schema(description = "旧交易密码（当未设置过交易密码时可不传）")
    private String oldPassword;

    @NotBlank(message = "新交易密码不能为空")
    @Schema(description = "新交易密码")
    private String newPassword;
}

