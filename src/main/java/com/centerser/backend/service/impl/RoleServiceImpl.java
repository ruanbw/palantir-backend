package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.common.OptionVo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.config.ApplicationConfiguration;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.mapper.RoleMapper;
import com.centerser.backend.mapper.RolePermissionMapper;
import com.centerser.backend.mapper.UserRoleMapper;
import com.centerser.backend.entity.role.Role;
import com.centerser.backend.entity.role_permission.RolePermission;
import com.centerser.backend.entity.user_role.UserRole;
import com.centerser.backend.constant.SaSessionConstant;
import com.centerser.backend.service.RoleService;
import com.centerser.backend.utils.AuthorityUtil;

import cn.dev33.satoken.stp.StpUtil;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final RolePermissionMapper rolePermissionMapper;

    private final UserRoleMapper userRoleMapper;

    private final ApplicationConfiguration applicationConfiguration;

    public RoleServiceImpl(RolePermissionMapper rolePermissionMapper, UserRoleMapper userRoleMapper, ApplicationConfiguration applicationConfiguration) {
        this.rolePermissionMapper = rolePermissionMapper;
        this.userRoleMapper = userRoleMapper;
        this.applicationConfiguration = applicationConfiguration;
    }

    @Override
    public List<String> listRoleCodesByUserId(Long userId) {
        User user = (User)StpUtil.getSession().get(SaSessionConstant.CURRENT_USER);
        if (AuthorityUtil.isSuperAdminAccount(user.getUsername(), applicationConfiguration.getSuperAdmin())) {
            return List.of(applicationConfiguration.getSuperAdminRoleCode());
        }
        List<Long> roleIds = userRoleMapper
                .selectList(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId))
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        return this.listByIds(roleIds).stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> listRoleIdsByUserId(Long userId) {
        List<Long> roleIds = userRoleMapper
                .selectList(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId))
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        return this.listByIds(roleIds).stream()
                .map(Role::getId)
                .collect(Collectors.toList());
    }

    @Override
    public List<OptionVo> listRoleOptions(String keyword) {
        QueryWrapper<Role> qw = new QueryWrapper<>();
        qw.like(StringUtils.isNotBlank(keyword), "role_name", keyword);
        qw.orderByAsc("id");
        // 下拉列表兜底：防止数据量过大导致前端渲染压力
        qw.last("LIMIT 500");

        List<Role> list = this.list(qw);
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }

        return list.stream().map(r -> {
            OptionVo vo = new OptionVo();
            vo.setLabel(r.getRoleName());
            vo.setValue(r.getId());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Page<Role> page(Long current, Long size, String roleName) {
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(roleName), "role_name", roleName);
        Page<Role> rolePage = this.page(new Page<>(current, size), queryWrapper);
        attachPermissions(rolePage.getRecords());
        return rolePage;
    }

    @Override
    public Role getRole(String roleCode) {
        return this.query().eq("role_code", roleCode).one();
    }

    @Override
    public Role findRole(Long roleId) {
        Role role = this.getById(roleId);
        if (role != null) {
            attachPermissions(Collections.singletonList(role));
        }
        return role;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveRole(Role role) {
        return saveRole(role, Collections.emptyList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveRole(Role role, List<Long> permissionIds) {
        boolean saved = this.save(role);
        if (!saved) {
            return false;
        }
        syncRolePermissions(role.getId(), permissionIds);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateRole(Role role) {
        return updateRole(role, Collections.emptyList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateRole(Role role, List<Long> permissionIds) {
        boolean updated = this.updateById(role);
        if (!updated) {
            return false;
        }
        syncRolePermissions(role.getId(), permissionIds);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteRole(Long roleId) {
        Long userRefCount = userRoleMapper
                .selectCount(new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, roleId));
        if (userRefCount != null && userRefCount > 0) {
            return false;
        }
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        return this.removeById(roleId);
    }

    private void syncRolePermissions(Long roleId, List<Long> permissionIds) {
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        if (permissionIds == null) {
            return;
        }
        List<Long> distinctPermissionIds = permissionIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(distinctPermissionIds)) {
            return;
        }
        for (Long permissionId : distinctPermissionIds) {
            RolePermission relation = new RolePermission();
            relation.setRoleId(roleId);
            relation.setPermissionId(permissionId);
            rolePermissionMapper.insert(relation);
        }
    }

    /**
     * 附加权限
     * 
     * @param roles 角色列表
     */
    private void attachPermissions(List<Role> roles) {
        if (CollectionUtils.isEmpty(roles)) {
            return;
        }
        List<Long> roleIds = roles.stream()
                .map(Role::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        // 查询角色权限关系
        List<RolePermission> relations = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds));
        // 将角色权限关系按角色ID分组
        Map<Long, List<Long>> permissionMap = relations.stream()
                .collect(Collectors.groupingBy(
                        RolePermission::getRoleId,
                        Collectors.mapping(RolePermission::getPermissionId, Collectors.toList())));
        // 设置角色权限
        for (Role role : roles) {
            List<Long> permissions = permissionMap.get(role.getId());
            if (permissions == null) {
                role.setPermissionIds(new ArrayList<>());
            } else {
                role.setPermissionIds(new ArrayList<>(permissions));
            }
        }
    }
}
