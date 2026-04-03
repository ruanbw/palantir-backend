package com.centerser.backend.entity.auth_login_request;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;

/**
 * 代理登录请求状态
 */
public enum AuthLoginRequestStatus implements IEnum<String> {
    pending("pending"),
    allowed("allowed"),
    denied("denied"),
    consumed("consumed");

    @EnumValue
    private final String value;

    AuthLoginRequestStatus(String value) {
        this.value = value;
    }

    @Override
    public String getValue() {
        return value;
    }
}

