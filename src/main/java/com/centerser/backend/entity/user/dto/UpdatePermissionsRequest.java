package com.centerser.backend.entity.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 更新用户权限请求 DTO
 *
 * @author rbw
 * @since 2026-04-07
 */
@Data
@Schema(description = "更新用户权限请求")
public class UpdatePermissionsRequest {

    /**
     * 权限码列表
     */
    @Schema(description = "权限码列表", example = "[\"member:login:toggle\", \"member:balance:adjust\"]")
    private List<String> permissionCodes;
}
