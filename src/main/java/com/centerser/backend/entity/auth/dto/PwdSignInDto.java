package com.centerser.backend.entity.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 密码登录请求实体
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Data
@Schema(description = "密码登录请求实体")
public class PwdSignInDto {

    @NotBlank(message = "用户名不能为空。")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空。")
    @Schema(description = "密码")
    private String password;

    /**
     * 管理端登录类型：SYSTEM / AGENT
     * - SYSTEM：系统用户登录（立即返回 token）
     * - AGENT：代理用户登录（可能进入 pending，等待后台审核）
     */
    @Schema(description = "登录类型（SYSTEM/AGENT）", example = "SYSTEM")
    private String loginType;
}
