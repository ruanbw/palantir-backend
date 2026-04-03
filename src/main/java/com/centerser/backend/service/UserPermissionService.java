package com.centerser.backend.service;

import java.util.List;

import com.centerser.backend.entity.permission.vo.RouteRecordVo;

/**
 * 用户权限服务
 * 
 * @author rbw
 * @since 2026-01-14
 */
public interface UserPermissionService {
    /**
     * 根据用户ID查询权限代码列表
     * 
     * @param userId 用户ID
     * @return 权限代码列表
     */
    List<String> listCodesByUserId(Long userId);

    /**
     * 根据用户ID查询权限路由列表
     * 
     * @param userId 用户ID
     * @return 权限路由列表
     */
    List<RouteRecordVo> listRoutesByUserId(Long userId);
}
