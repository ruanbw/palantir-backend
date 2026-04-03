package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.PermissionConverter;
import com.centerser.backend.entity.permission.vo.PermissionTreeVo;
import com.centerser.backend.mapper.PermissionMapper;
import com.centerser.backend.mapper.RolePermissionMapper;
import com.centerser.backend.entity.permission.Permission;
import com.centerser.backend.entity.role_permission.RolePermission;
import com.centerser.backend.service.PermissionService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    private final RolePermissionMapper rolePermissionMapper;

    public PermissionServiceImpl(RolePermissionMapper rolePermissionMapper) {
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    public List<PermissionTreeVo> listPermissionTree() {
        // 查询所有权限，并按排序字段升序排序
        List<Permission> permissions = this.query().orderByAsc("\"order\"").list();
        if (permissions.isEmpty()) {
            return new ArrayList<>();
        }
        // 先转换为权限树列表
        List<PermissionTreeVo> permissionTrees = PermissionConverter.INSTANCE.toPermissionTree(permissions);
        // 再构建权限树
        Map<Long, PermissionTreeVo> permissionMap = new HashMap<>(permissions.size());
        List<PermissionTreeVo> roots = new ArrayList<>();

        permissionTrees.forEach(permission -> {
            permission.setChildren(new ArrayList<PermissionTreeVo>());
            permissionMap.put(permission.getId(), permission);
        });

        for (PermissionTreeVo permission : permissionTrees) {
            Long parentId = permission.getParentId();
            if (parentId == null || parentId == 0L) {
                roots.add(permission);
                continue;
            }

            PermissionTreeVo parent = permissionMap.get(parentId);
            if (parent != null) {
                parent.getChildren().add(permission);
            } else {
                roots.add(permission);
            }
        }

        // 递归对每个节点的 children 进行升序排序
        sortTreeByOrder(roots);
        return roots;
    }

    /**
     * 对权限树按排序字段升序排序
     * 
     * @param nodes 权限树节点列表
     */
    private void sortTreeByOrder(List<PermissionTreeVo> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        // 先排自身
        nodes.sort((a, b) -> {
            int ao = a.getOrder() == null ? 0 : a.getOrder();
            int bo = b.getOrder() == null ? 0 : b.getOrder();
            return Integer.compare(ao, bo);
        });
        // 再排子节点
        nodes.forEach(n -> {
            n.getChildren().sort((a, b) -> {
                int ao = a.getOrder() == null ? 0 : a.getOrder();
                int bo = b.getOrder() == null ? 0 : b.getOrder();
                return Integer.compare(ao, bo);
            });
            sortTreeByOrder(n.getChildren());
        });
    }

    @Override
    public Permission findPermission(Long permissionId) {
        return this.getById(permissionId);
    }

    @Override
    public Boolean savePermission(Permission permission) {
        return this.save(permission);
    }

    @Override
    public Boolean updatePermission(Permission permission) {
        return this.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deletePermission(Long permissionId) {
        Long refCount = rolePermissionMapper.selectCount(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getPermissionId, permissionId));
        if (refCount != null && refCount > 0) {
            return false;
        }
        return this.removeById(permissionId);
    }
}
