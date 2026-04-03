package com.centerser.backend.entity.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录请求状态（前端轮询）
 */
@Data
@Schema(description = "登录请求状态（轮询）")
public class LoginRequestStatusVo {
    @Schema(description = "状态：pending/allowed/denied", example = "pending")
    private String status;

    @Schema(description = "提示信息（denied 等）")
    private String message;

    @Schema(description = "令牌名称（allowed 时返回）")
    private String tokenName;

    @Schema(description = "访问令牌（allowed 时返回）")
    private String accessToken;

    @Schema(description = "过期时间（秒）（allowed 时返回）")
    private Long expiresIn;
}

