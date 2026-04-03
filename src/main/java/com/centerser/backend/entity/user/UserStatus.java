package com.centerser.backend.entity.user;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;

/**
 * 用户状态
 * 
 * @author rbw
 * @since 2026-01-14
 */
public enum UserStatus implements IEnum<String> {
    /**
     * 正常
     */
    normal("normal"),
    /**
     * 冻结
     */
    frozen("frozen"),
    /**
     * 删除
     */
    deleted("deleted"),;

    /**
     * 值
     */
    @EnumValue
    private final String value;

    /**
     * 构造函数
     * 
     * @param value 值
     */
    UserStatus(String value) {
        this.value = value;
    }

    /**
     * 获取值
     * 
     * @return 值
     */
    @Override
    public String getValue() {
        return value;
    }
}
