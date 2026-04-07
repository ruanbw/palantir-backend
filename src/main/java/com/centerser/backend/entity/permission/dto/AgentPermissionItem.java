package com.centerser.backend.entity.permission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 代理权限项 DTO
 *
 * @author rbw
 * @since 2026-04-07
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "代理权限项")
public class AgentPermissionItem {

    /**
     * 权限码
     */
    @Schema(description = "权限码", example = "member:login:toggle")
    private String code;

    /**
     * 权限标签/描述
     */
    @Schema(description = "权限标签", example = "允许控制会员登录")
    private String label;
}
