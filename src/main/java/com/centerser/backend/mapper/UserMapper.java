package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.user.User;

import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}
