package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.auth_login_request.AuthLoginRequest;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuthLoginRequestMapper extends BaseMapper<AuthLoginRequest> {
}

