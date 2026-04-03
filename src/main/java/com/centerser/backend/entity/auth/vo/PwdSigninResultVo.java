package com.centerser.backend.entity.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端密码登录返回（支持 allowed / pending / denied）
 */
@Data
@Schema(description = "密码登录返回（allowed/pending/denied）")
public class PwdSigninResultVo {

    @Schema(description = "状态：allowed/pending/denied", example = "allowed")
    private String status;

    @Schema(description = "pending 时的请求ID", example = "d8b0b0d4e43d4a1ca1d2d5a4b6c7d8e9")
    private String requestId;

    @Schema(description = "提示信息（denied 或其它情况）")
    private String message;

    @Schema(description = "令牌名称")
    private String tokenName;

    @Schema(description = "访问令牌")
    private String accessToken;

    @Schema(description = "过期时间（秒）")
    private Long expiresIn;
}

