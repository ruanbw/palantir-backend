package com.centerser.backend.entity.permission;

/**
 * 徽标类型
 * 
 * @author rbw
 * @since 2026-01-14
 */
public enum BadgeType {
    dot("dot"),
    normal("normal");

    private final String value;

    BadgeType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
