package com.centerser.backend.entity.auth.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录成功响应实体
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Schema(description = "登录成功响应")
@Data
public class SigninSuccessVo {

    @Schema(description = "令牌名称")
    private String tokenName;
    @Schema(description = "访问令牌")
    private String accessToken;
    @Schema(description = "过期时间（秒）")
    private Long expiresIn;
}
