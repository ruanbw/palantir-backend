package com.centerser.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.centerser.backend.entity.permission.vo.RouteRecordVo;
import com.centerser.backend.entity.user.vo.UserPermissionVo;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户权限缓存服务
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Service
public class UserPermissionCacheService {

    /**
     * 用户权限缓存前缀
     */
    private static final String USER_PERMISSION_KEY_PREFIX = "user:permission:";
    /**
     * 用户角色代码缓存前缀
     */
    private static final String ROLE_CODES_KEY_PREFIX = "user:role:codes:";

    /**
     * 缓存过期时间：24小时
     */
    private static final long CACHE_EXPIRE_HOURS = 24;

    private final RedisTemplate<String, UserPermissionVo> userPermissionRedisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final UserPermissionService userPermissionService;
    private final RoleService roleService;
    private final ObjectMapper objectMapper;

    public UserPermissionCacheService(
            RedisTemplate<String, UserPermissionVo> userPermissionRedisTemplate,
            StringRedisTemplate stringRedisTemplate,
            UserPermissionService userPermissionService,
            RoleService roleService,
            ObjectMapper objectMapper) {
        this.userPermissionRedisTemplate = userPermissionRedisTemplate;
        this.stringRedisTemplate = stringRedisTemplate;
        this.userPermissionService = userPermissionService;
        this.roleService = roleService;
        this.objectMapper = objectMapper;
    }

    /**
     * 获取用户权限信息（先查缓存，再查数据库）
     * 
     * @param userId 用户ID
     * @return 用户权限信息
     */
    public UserPermissionVo getUserPermission(Long userId) {
        String key = USER_PERMISSION_KEY_PREFIX + userId;
        UserPermissionVo cached = userPermissionRedisTemplate.opsForValue().get(key);

        if (cached != null) {
            return cached;
        }

        // 缓存未命中，查询数据库
        List<String> codes = userPermissionService.listCodesByUserId(userId);
        List<RouteRecordVo> routes = userPermissionService.listRoutesByUserId(userId);

        // 构建 UserPermissionVo 对象
        UserPermissionVo userPermission = new UserPermissionVo();
        userPermission.setCodes(codes);
        userPermission.setRoutes(routes);

        // 写入缓存（包括空对象，防止缓存穿透）
        userPermissionRedisTemplate.opsForValue().set(key, userPermission, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);

        return userPermission;
    }

    /**
     * 获取用户权限代码列表（先查缓存，再查数据库）
     * 
     * @param userId 用户ID
     * @return 权限代码列表
     */
    public List<String> getPermissionCodes(Long userId) {
        // 优先从缓存的 UserPermissionVo 中提取
        String key = USER_PERMISSION_KEY_PREFIX + userId;
        UserPermissionVo cached = userPermissionRedisTemplate.opsForValue().get(key);

        if (cached != null && cached.getCodes() != null) {
            return cached.getCodes();
        }

        // 缓存未命中，调用 getUserPermission 获取完整对象
        UserPermissionVo userPermission = getUserPermission(userId);
        return userPermission.getCodes() != null ? userPermission.getCodes() : new ArrayList<>();
    }

    /**
     * 获取用户角色代码列表（先查缓存，再查数据库）
     * 
     * @param userId 用户ID
     * @return 角色代码列表
     */
    public List<String> getRoleCodes(Long userId) {
        String key = ROLE_CODES_KEY_PREFIX + userId;
        String cached = stringRedisTemplate.opsForValue().get(key);

        if (cached != null) {
            try {
                return objectMapper.readValue(cached, new TypeReference<List<String>>() {
                });
            } catch (Exception e) {
                // 反序列化失败，清除缓存，继续查询数据库
                stringRedisTemplate.delete(key);
            }
        }

        // 缓存未命中，查询数据库
        List<String> roleCodes = roleService.listRoleCodesByUserId(userId);

        // 写入缓存（包括空列表，防止缓存穿透）
        try {
            String json = objectMapper.writeValueAsString(roleCodes);
            if (json != null) {
                stringRedisTemplate.opsForValue().set(key, json, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            }
        } catch (Exception e) {
            // 序列化失败，不缓存，但不影响业务逻辑
        }

        return roleCodes;
    }

    /**
     * 清除用户所有权限缓存
     * 
     * @param userId 用户ID
     */
    public void evictUserCache(Long userId) {
        String userPermissionKey = USER_PERMISSION_KEY_PREFIX + userId;
        String roleCodesKey = ROLE_CODES_KEY_PREFIX + userId;

        userPermissionRedisTemplate.delete(userPermissionKey);
        stringRedisTemplate.delete(roleCodesKey);
    }
}
