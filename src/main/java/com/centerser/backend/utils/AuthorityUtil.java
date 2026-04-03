package com.centerser.backend.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * 权限校验工具类
 * 
 * @author rbw
 * @since 2026-01-14
 */
public class AuthorityUtil {

    /**
     * 是否为超级管理员账号
     *
     * @param username   用户名
     * @param superAdmin 超级管理员账号
     * @return boolean
     */
    public static boolean isSuperAdminAccount(String username, String superAdmin) {
        if (StringUtils.isBlank(superAdmin)) {
            return false;
        }
        if (StringUtils.isBlank(username)) {
            return false;
        }
        return StringUtils.equals(username, superAdmin);
    }
}
