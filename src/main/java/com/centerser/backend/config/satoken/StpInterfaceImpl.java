package com.centerser.backend.config.satoken;

import cn.dev33.satoken.stp.StpInterface;
import org.springframework.stereotype.Component;

import com.centerser.backend.service.UserPermissionCacheService;

import java.util.List;

/**
 * Sa-Token 自定义 StpInterface 实现
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    private final UserPermissionCacheService userPermissionCacheService;

    public StpInterfaceImpl(UserPermissionCacheService userPermissionCacheService) {
        this.userPermissionCacheService = userPermissionCacheService;
    }

    /**
     * 返回当前账号的权限编码列表
     * @param loginId  slide
     * @param loginType 登陆类型
     * @return 权限编码列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        if ("member".equals(loginType)) {
            return List.of();
        }
        Long userId = toAdminUserId(loginId);
        if (userId == null) {
            return List.of();
        }
        // 从缓存中获取权限代码，缓存未命中时自动查询数据库并写入缓存
        return userPermissionCacheService.getPermissionCodes(userId);
    }

    /**
     * 返回一个账号所拥有的角色标识集合 (权限与角色可分开校验)
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        if ("member".equals(loginType)) {
            return List.of();
        }
        Long userId = toAdminUserId(loginId);
        if (userId == null) {
            return List.of();
        }
        // 从缓存中获取角色代码，缓存未命中时自动查询数据库并写入缓存
        return userPermissionCacheService.getRoleCodes(userId);
    }

    private Long toAdminUserId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        if (loginId instanceof Long l) {
            return l;
        }
        try {
            return Long.parseLong(loginId.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
