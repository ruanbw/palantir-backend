package com.centerser.backend.entity.user;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 用户类型（系统用户/代理用户）
 *
 * @author rbw
 * @since 2026-03-26
 */
public enum UserType implements IEnum<String> {
    /**
     * 系统用户（后台管理等）
     */
    system("system"),
    /**
     * 代理用户（可作为会员归属代理）
     */
    agent("agent");

    @EnumValue
    private final String value;

    UserType(String value) {
        this.value = value;
    }

    @Override
    @JsonValue
    public String getValue() {
        return value;
    }
}

