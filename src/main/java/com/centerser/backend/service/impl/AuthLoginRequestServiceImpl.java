package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.entity.auth_login_request.AuthLoginRequest;
import com.centerser.backend.mapper.AuthLoginRequestMapper;
import com.centerser.backend.service.AuthLoginRequestService;
import org.springframework.stereotype.Service;

@Service
public class AuthLoginRequestServiceImpl
        extends ServiceImpl<AuthLoginRequestMapper, AuthLoginRequest>
        implements AuthLoginRequestService {
}

