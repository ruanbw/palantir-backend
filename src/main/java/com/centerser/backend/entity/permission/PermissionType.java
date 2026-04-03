package com.centerser.backend.entity.permission;

/**
 * 权限类型
 * 
 * @author rbw
 * @since 2026-01-14
 */
public enum PermissionType {
    catalog("catalog"),
    menu("menu"),
    button("button"),
    embedded("embedded"),
    link("link");

    private final String value;

    PermissionType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
