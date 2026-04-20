package com.centerser.backend.utils;

import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import org.apache.commons.lang3.StringUtils;

/**
 * 数据脱敏工具类：对敏感字段进行遮盖处理，供代理用户查看时使用
 */
public final class DataMaskingUtil {

    private DataMaskingUtil() {}

    /**
     * 判断当前登录用户是否为代理用户，需要脱敏
     */
    public static boolean shouldMask() {
        try {
            User currentUser = AgentScopeHelper.getCurrentUser();
            return currentUser != null && currentUser.getType() == UserType.agent;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 用户名脱敏：保留首尾各2字符，中间用 ** 替代
     * 例：astest69 -> as**69
     */
    public static String maskUsername(String username) {
        if (StringUtils.isBlank(username)) return username;
        if (username.length() <= 2) return username;
        if (username.length() <= 4) {
            return username.substring(0, 2) + "**";
        }
        return username.substring(0, 2) + "**" + username.substring(username.length() - 2);
    }

    /**
     * 手机号脱敏：保留前3位和后4位，中间用 **** 替代
     * 例：13812345678 -> 138****5678
     */
    public static String maskMobile(String mobile) {
        if (StringUtils.isBlank(mobile)) return mobile;
        if (mobile.length() >= 7) {
            return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
        }
        // 短号码：保留首尾各1位
        if (mobile.length() > 2) {
            return mobile.substring(0, 1) + "**" + mobile.substring(mobile.length() - 1);
        }
        return mobile;
    }
}
