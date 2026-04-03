package com.centerser.backend.entity.permission;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 徽标变体
 * 
 * @author rbw
 * @since 2026-01-14
 */
public enum BadgeVariants {
    _default("default"),
    destructive("destructive"),
    primary("primary"),
    success("success"),
    warning("warning");

    @EnumValue
    private final String value;

    BadgeVariants(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
