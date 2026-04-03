package com.centerser.backend.entity.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.AssertTrue;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 密码注册请求实体
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Data
@Schema(description = "密码注册请求实体")
public class PwdSignupDto {
    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    @Schema(description = "确认密码")
    private String confirmPassword;

    @AssertTrue(message = "密码与确认密码不一致")
    public boolean isPasswordValid() {
        return password != null && password.equals(confirmPassword);
    }
}
