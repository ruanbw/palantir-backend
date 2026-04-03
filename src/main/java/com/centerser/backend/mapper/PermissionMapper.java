package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.permission.Permission;

import org.apache.ibatis.annotations.Mapper;

/**
 * 权限Mapper
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

}
