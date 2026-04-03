package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 修改登录密码 DTO（会员端）
 */
@Data
@Schema(description = "修改登录密码DTO")
public class ChangeLoginPasswordDto {

    @NotBlank(message = "旧登录密码不能为空")
    @Schema(description = "旧登录密码")
    private String oldPassword;

    @NotBlank(message = "新登录密码不能为空")
    @Schema(description = "新登录密码")
    private String newPassword;
}

