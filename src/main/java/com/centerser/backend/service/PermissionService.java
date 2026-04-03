package com.centerser.backend.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.permission.Permission;
import com.centerser.backend.entity.permission.vo.PermissionTreeVo;

/**
 * 权限服务
 * 
 * @author rbw
 * @since 2026-01-14
 */
public interface PermissionService extends IService<Permission> {

    /**
     * 查询权限列表
     * 
     * @return 权限列表
     */
    List<PermissionTreeVo> listPermissionTree();

    /**
     * 查询权限信息
     * 
     * @param permissionId 权限ID
     * @return 权限信息
     */
    Permission findPermission(Long permissionId);

    /**
     * 保存权限
     * 
     * @param permission 权限
     * @return 是否成功
     */
    Boolean savePermission(Permission permission);

    /**
     * 更新权限
     * 
     * @param permission 权限
     * @return 是否成功
     */
    Boolean updatePermission(Permission permission);

    /**
     * 删除权限
     * 
     * @param permissionId 权限ID
     * @return 是否成功
     */
    Boolean deletePermission(Long permissionId);
}
