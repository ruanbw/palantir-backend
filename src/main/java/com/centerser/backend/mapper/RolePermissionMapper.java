package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.role_permission.RolePermission;

import org.apache.ibatis.annotations.Mapper;

/**
 * 角色权限Mapper
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {
}
