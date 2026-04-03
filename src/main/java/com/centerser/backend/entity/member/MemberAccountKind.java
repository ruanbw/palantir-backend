package com.centerser.backend.entity.member;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;

/**
 * 会员账号类型：测试 / 正式
 */
public enum MemberAccountKind implements IEnum<String> {

    /**
     * 测试账号
     */
    test("test"),

    /**
     * 正式账号
     */
    formal("formal");

    @EnumValue
    private final String value;

    MemberAccountKind(String value) {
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
        for (MemberAccountKind kind : values()) {
            if (kind.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
