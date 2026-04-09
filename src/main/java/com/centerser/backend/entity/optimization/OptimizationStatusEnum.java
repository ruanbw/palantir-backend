package com.centerser.backend.entity.optimization;

import lombok.Getter;

/**
 * 优化记录状态枚举
 */
@Getter
public enum OptimizationStatusEnum {

    SUBMITTED("submitted", "已提交"),
    COMPLETED("completed", "已完成");

    private final String value;
    private final String desc;

    OptimizationStatusEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    /**
     * 根据值获取枚举
     */
    public static OptimizationStatusEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (OptimizationStatusEnum status : values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断值是否有效
     */
    public static boolean isValid(String value) {
        return getByValue(value) != null;
    }
}
