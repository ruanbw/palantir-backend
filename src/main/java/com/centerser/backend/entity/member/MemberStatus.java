package com.centerser.backend.entity.member;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;

/**
 * 会员状态
 */
public enum MemberStatus implements IEnum<String> {

    /**
     * 待激活（前台注册默认）
     */
    pending("pending"),

    /**
     * 正常（允许登录）
     */
    normal("normal");

    @EnumValue
    private final String value;

    MemberStatus(String value) {
        this.value = value;
    }

    @Override
    public String getValue() {
        return value;
    }

    public static boolean isValid(String value) {
        if (value == null) {
            return false;
        }
        for (MemberStatus status : values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}

