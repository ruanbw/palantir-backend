package com.centerser.backend.controller;

import com.centerser.backend.entity.permission.vo.PermissionTreeVo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.PermissionConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.permission.Permission;
import com.centerser.backend.entity.permission.PermissionType;
import com.centerser.backend.entity.permission.dto.SavePermissionDto;
import com.centerser.backend.entity.permission.dto.UpdatePermissionDto;
import com.centerser.backend.service.PermissionService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

/**
 * 权限管理接口
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Tag(name = "权限管理", description = "权限管理接口")
@RestController
@RequestMapping("/permissions")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    /**
     * 权限树
     * 
     * @return 权限树
     */
    @Operation(summary = "权限树", description = "获取所有权限树")
    @GetMapping
    @OperationLogAnnotation(module = "权限管理", type = "QUERY", description = "获取所有权限树")
    public ApiResult<List<PermissionTreeVo>> tree() {
        List<PermissionTreeVo> permissions = permissionService.listPermissionTree();
        return ApiResult.success(permissions);
    }

    /**
     * 权限详情
     * 
     * @param permissionId 权限ID
     * @return 权限信息
     */
    @Operation(summary = "权限详情", description = "根据ID查询权限信息")
    @GetMapping("{permissionId}")
    @OperationLogAnnotation(module = "权限管理", type = "QUERY", description = "根据ID查询权限信息")
    public ApiResult<Permission> findOne(@PathVariable("permissionId") Long permissionId) {
        Permission permission = permissionService.findPermission(permissionId);
        if (permission == null) {
            return ApiResult.error("权限不存在");
        }
        return ApiResult.success(permission);
    }

    /**
     * 创建权限
     * 
     * @param dto 创建权限请求实体
     * @return 是否成功
     */
    @Operation(summary = "创建权限", description = "创建新权限")
    @PostMapping
    @OperationLogAnnotation(module = "权限管理", type = "CREATE", description = "创建新权限")
    public ApiResult<Void> save(@RequestBody SavePermissionDto dto) {
        Permission permission = PermissionConverter.INSTANCE.toPermission(dto);
        Boolean saved = permissionService.savePermission(permission);
        if (!saved) {
            return ApiResult.error("权限保存失败");
        }
        return ApiResult.success();
    }

    /**
     * 更新权限
     * 
     * @param dto 更新权限请求实体
     * @return 是否成功
     */
    @Operation(summary = "更新权限", description = "更新权限信息")
    @PutMapping
    @OperationLogAnnotation(module = "权限管理", type = "UPDATE", description = "更新权限信息")
    public ApiResult<Void> update(@RequestBody UpdatePermissionDto dto) {
        Permission existingPermission = permissionService.findPermission(dto.getId());
        if (existingPermission == null) {
            return ApiResult.error("权限不存在");
        }
        Permission permission = PermissionConverter.INSTANCE.toPermission(dto);
        // 如果权限类型为嵌入式或链接，则设置组件为IFrameView
        if (permission.getType() == PermissionType.embedded || permission.getType() == PermissionType.link) {
            permission.setComponent("IFrameView");
        }
        Boolean updated = permissionService.updatePermission(permission);
        if (!updated) {
            return ApiResult.error("权限更新失败");
        }
        return ApiResult.success();
    }

    /**
     * 删除权限
     * 
     * @param permissionId 权限ID
     * @return 是否成功
     */
    @Operation(summary = "删除权限", description = "删除指定权限")
    @DeleteMapping("{permissionId}")
    @OperationLogAnnotation(module = "权限管理", type = "DELETE", description = "根据ID删除权限")
    public ApiResult<Void> delete(@PathVariable("id") Long permissionId) {
        Permission existingPermission = permissionService.findPermission(permissionId);
        if (existingPermission == null) {
            return ApiResult.error("权限不存在");
        }
        Boolean deleted = permissionService.deletePermission(permissionId);
        if (!deleted) {
            return ApiResult.error("权限存在引用，无法删除");
        }
        return ApiResult.success();
    }
}
