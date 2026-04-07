package com.centerser.backend.controller;

import com.centerser.backend.entity.permission.dto.AgentPermissionItem;
import com.centerser.backend.entity.common.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 权限管理接口
 *
 * @author rbw
 * @since 2026-04-07
 */
@Tag(name = "权限管理", description = "权限管理接口")
@RestController
@RequestMapping("/permissions")
public class PermissionController {

    /**
     * 获取代理权限列表
     *
     * @return 代理权限列表
     */
    @Operation(summary = "获取代理权限列表", description = "获取所有可分配给代理用户的权限列表")
    @GetMapping("/agent")
    public ApiResult<List<AgentPermissionItem>> getAgentPermissions() {
        List<AgentPermissionItem> permissions = new ArrayList<>();

        permissions.add(new AgentPermissionItem("member:login:toggle", "允许控制会员登录"));
        permissions.add(new AgentPermissionItem("member:withdraw:toggle", "允许会员提现"));
        permissions.add(new AgentPermissionItem("member:balance:adjust", "允许加扣款操作"));
        permissions.add(new AgentPermissionItem("member:balance:gift", "允许赠送余额"));

        return ApiResult.success(permissions);
    }
}
