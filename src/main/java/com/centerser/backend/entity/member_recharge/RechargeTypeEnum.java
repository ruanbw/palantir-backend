package com.centerser.backend.entity.member_recharge;

import lombok.Getter;

/**
 * 充值类型枚举
 */
@Getter
public enum RechargeTypeEnum {

    RECHARGE("recharge", "充值"),
    REWARD("reward", "奖励"),
    REGISTER_REWARD("register_reward", "奖励"),
    CHAIN_BONUS("chain_bonus", "连单赠送");

    private final String value;
    private final String desc;

    RechargeTypeEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    /**
     * 根据值获取枚举
     */
    public static RechargeTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (RechargeTypeEnum type : values()) {
            if (type.getValue().equals(value)) {
                return type;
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
