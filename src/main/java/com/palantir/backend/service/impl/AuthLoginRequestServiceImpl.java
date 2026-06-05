package com.palantir.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.palantir.backend.entity.auth_login_request.AuthLoginRequest;
import com.palantir.backend.mapper.AuthLoginRequestMapper;
import com.palantir.backend.service.AuthLoginRequestService;
import org.springframework.stereotype.Service;

@Service
public class AuthLoginRequestServiceImpl
        extends ServiceImpl<AuthLoginRequestMapper, AuthLoginRequest>
        implements AuthLoginRequestService {
}

