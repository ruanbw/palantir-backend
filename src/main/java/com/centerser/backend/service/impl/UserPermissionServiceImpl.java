package com.centerser.backend.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.centerser.backend.config.ApplicationConfiguration;
import com.centerser.backend.constant.SaSessionConstant;
import com.centerser.backend.entity.permission.Permission;
import com.centerser.backend.entity.permission.PermissionType;
import com.centerser.backend.entity.permission.vo.RouteMetaVo;
import com.centerser.backend.entity.permission.vo.RouteRecordVo;
import com.centerser.backend.entity.role_permission.RolePermission;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user_role.UserRole;
import com.centerser.backend.mapper.RolePermissionMapper;
import com.centerser.backend.mapper.UserRoleMapper;
import com.centerser.backend.service.PermissionService;
import com.centerser.backend.service.UserPermissionService;
import com.centerser.backend.utils.AuthorityUtil;

import cn.dev33.satoken.stp.StpUtil;

@Service
public class UserPermissionServiceImpl implements UserPermissionService {

    private final ApplicationConfiguration applicationConfiguration;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionService permissionService;

    public UserPermissionServiceImpl(ApplicationConfiguration applicationConfiguration, UserRoleMapper userRoleMapper,
            RolePermissionMapper rolePermissionMapper, PermissionService permissionService) {
        this.applicationConfiguration = applicationConfiguration;
        this.userRoleMapper = userRoleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.permissionService = permissionService;
    }

    @Override
    public List<String> listCodesByUserId(Long userId) {
        User user = (User) StpUtil.getSession().get(SaSessionConstant.CURRENT_USER);
        if (AuthorityUtil.isSuperAdminAccount(user.getUsername(), applicationConfiguration.getSuperAdmin())) {
            return permissionService.list(new LambdaQueryWrapper<Permission>()
                    .in(Permission::getType,
                            Arrays.asList(PermissionType.button)))
                    .stream()
                    .map(Permission::getCode)
                    .filter(code -> code != null && !code.isEmpty())
                    .distinct()
                    .toList();
        }
        List<Long> roleIds = userRoleMapper
                .selectList(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId))
                .stream().map(UserRole::getRoleId).toList();
        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> permissionIds = rolePermissionMapper
                .selectList(new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds))
                .stream().map(RolePermission::getPermissionId).distinct().toList();
        if (permissionIds.isEmpty()) {
            return new ArrayList<>();
        }
        return permissionService.list(new LambdaQueryWrapper<Permission>().in(Permission::getId, permissionIds))
                .stream()
                .filter(p -> p.getType() != null
                        && (p.getType() == PermissionType.button || p.getType() == PermissionType.link))
                .map(Permission::getCode)
                .filter(code -> code != null && !code.isEmpty())
                .distinct()
                .toList();
    }

    @Override
    public List<RouteRecordVo> listRoutesByUserId(Long userId) {
        User user = (User) StpUtil.getSession().get(SaSessionConstant.CURRENT_USER);
        if (AuthorityUtil.isSuperAdminAccount(user.getUsername(), applicationConfiguration.getSuperAdmin())) {
            List<Permission> permissions = permissionService.list(new LambdaQueryWrapper<Permission>()
                    .in(Permission::getType,
                            Arrays.asList(PermissionType.menu, PermissionType.catalog, PermissionType.link,PermissionType.embedded)));
            if (permissions.isEmpty()) {
                return new ArrayList<>();
            }
            permissions.sort((a, b) -> {
                Integer ao = a.getOrder();
                Integer bo = b.getOrder();
                int ai = ao == null ? 0 : ao;
                int bi = bo == null ? 0 : bo;
                return Integer.compare(ai, bi);
            });
            Map<Long, RouteRecordVo> routeMap = new HashMap<>();
            List<RouteRecordVo> roots = new ArrayList<>();
            for (Permission p : permissions) {
                if (p.getType() == null || (p.getType() != PermissionType.menu && p.getType() != PermissionType.catalog && p.getType() != PermissionType.link && p.getType() != PermissionType.embedded)) {
                    continue;
                }
                RouteRecordVo r = toRoute(p);
                routeMap.put(p.getId(), r);
            }
            for (Permission p : permissions) {
                if (!routeMap.containsKey(p.getId())) {
                    continue;
                }
                Long parentId = p.getParentId();
                RouteRecordVo current = routeMap.get(p.getId());
                if (parentId == null || parentId == 0L || !routeMap.containsKey(parentId)) {
                    roots.add(current);
                } else {
                    routeMap.get(parentId).getChildren().add(current);
                }
            }
            return roots;
        }
        List<Long> roleIds = userRoleMapper
                .selectList(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId))
                .stream().map(UserRole::getRoleId).toList();
        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> permissionIds = rolePermissionMapper
                .selectList(new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds))
                .stream().map(RolePermission::getPermissionId).distinct().toList();
        if (permissionIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Permission> permissions = permissionService
                .list(new LambdaQueryWrapper<Permission>().in(Permission::getId, permissionIds));
        if (permissions.isEmpty()) {
            return new ArrayList<>();
        }
        permissions.sort((a, b) -> {
            Integer ao = a.getOrder();
            Integer bo = b.getOrder();
            int ai = ao == null ? 0 : ao;
            int bi = bo == null ? 0 : bo;
            return Integer.compare(ai, bi);
        });
        Map<Long, RouteRecordVo> routeMap = new HashMap<>();
        List<RouteRecordVo> roots = new ArrayList<>();
        for (Permission p : permissions) {
            if (p.getType() == null || (p.getType() != PermissionType.menu && p.getType() != PermissionType.catalog && p.getType() != PermissionType.link && p.getType() != PermissionType.embedded)) {
                continue;
            }
            RouteRecordVo r = toRoute(p);
            routeMap.put(p.getId(), r);
        }
        for (Permission p : permissions) {
            if (!routeMap.containsKey(p.getId())) {
                continue;
            }
            Long parentId = p.getParentId();
            RouteRecordVo current = routeMap.get(p.getId());
            if (parentId == null || parentId == 0L || !routeMap.containsKey(parentId)) {
                roots.add(current);
            } else {
                routeMap.get(parentId).getChildren().add(current);
            }
        }
        return roots;
    }

    /**
     * 将权限转换为路由记录
     * 
     * @param p 权限
     * @return 路由记录
     */
    private RouteRecordVo toRoute(Permission p) {
        RouteRecordVo r = new RouteRecordVo();
        r.setName(p.getName());
        r.setPath(p.getPath());
        r.setComponent(p.getComponent());
        r.setRedirect(p.getRedirect());
        r.setType(p.getType());
        RouteMetaVo m = new RouteMetaVo();
        m.setTitle(p.getTitle());
        m.setIcon(p.getIcon());
        m.setOrder(p.getOrder());
        m.setAffix(p.getAffixTab() != null && p.getAffixTab());
        m.setActiveIcon(p.getActiveIcon());
        m.setCurrentActiveMenu(p.getActivePath());
        m.setBadge(p.getBadge());
        m.setBadgeType(p.getBadgeType());
        m.setBadgeVariants(p.getBadgeVariants());
        m.setLink(p.getLink());
        m.setIframeSrc(p.getIframeSrc());
        m.setIgnoreAccess(Boolean.TRUE.equals(p.getIgnoreAccess()));
        m.setKeepAlive(Boolean.TRUE.equals(p.getKeepAlive()));
        m.setHideChildrenInMenu(Boolean.TRUE.equals(p.getHideChildrenInMenu()));
        m.setHideInBreadcrumb(Boolean.TRUE.equals(p.getHideInBreadcrumb()));
        m.setHideInMenu(Boolean.TRUE.equals(p.getHideInMenu()));
        m.setHideInTab(Boolean.TRUE.equals(p.getHideInTab()));
        m.setCarryParam(p.getQuery() != null && !p.getQuery().isEmpty());
        m.setMenuVisibleWithForbidden(Boolean.TRUE.equals(p.getMenuVisibleWithForbidden()));
        if (p.getAuthority() != null && !p.getAuthority().isEmpty()) {
            String[] arr = p.getAuthority().split(",");
            List<String> list = new ArrayList<>();
            for (String s : arr) {
                String t = s.trim();
                if (!t.isEmpty()) {
                    list.add(t);
                }
            }
            m.setAuthority(list);
        }
        r.setMeta(m);
        return r;
    }
}
