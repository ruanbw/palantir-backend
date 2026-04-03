package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.user_role.UserRole;

import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色Mapper
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
}
