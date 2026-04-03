package com.centerser.backend.constant;

/**
 * 应用级 Redis 键名
 */
public final class RedisCacheKeys {

    private RedisCacheKeys() {
    }

    /**
     * 提款抢单是否上班：true 允许（在单会员未禁止提现前提下）会员主动提现；键不存在或 false 则全局禁止。
     */
    public static final String MEMBER_WITHDRAW_GRAB_SHIFT_ON = "app:member:withdraw-grab-shift-on";
}
