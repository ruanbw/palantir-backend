package com.centerser.backend.utils;

import cn.dev33.satoken.stp.StpUtil;
import com.centerser.backend.constant.SaSessionConstant;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;

/**
 * 代理数据范围工具类：根据当前登录用户判断是否需要按代理过滤数据
 */
public final class AgentScopeHelper {

    private AgentScopeHelper() {}

    /**
     * 获取当前登录用户的代理过滤 ID。
     * @return 如果当前用户是 agent 类型，返回其 user.getId()；如果是 system 类型返回 null（不过滤）
     */
    public static Long getAgentUserIdFilter() {
        User currentUser = getCurrentUser();
        if (currentUser == null || currentUser.getType() == null) {
            return null;
        }
        return currentUser.getType() == UserType.agent ? currentUser.getId() : null;
    }

    /**
     * 获取当前代理用户的用户名（用于 agentUsername 字段过滤）。
     * @return 如果当前用户是 agent 类型，返回其 username；否则返回 null
     */
    public static String getAgentUsernameFilter() {
        User currentUser = getCurrentUser();
        if (currentUser == null || currentUser.getType() == null) {
            return null;
        }
        return currentUser.getType() == UserType.agent ? currentUser.getUsername() : null;
    }

    /**
     * 获取当前登录用户（后台管理体系）
     */
    public static User getCurrentUser() {
        try {
            return (User) StpUtil.getSession().get(SaSessionConstant.CURRENT_USER);
        } catch (Exception e) {
            return null;
        }
    }
}
