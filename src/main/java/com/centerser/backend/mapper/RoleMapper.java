package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.role.Role;

import org.apache.ibatis.annotations.Mapper;

/**
 * 角色Mapper
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

}
