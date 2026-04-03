package com.centerser.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.centerser.backend.entity.common.Page;
import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.OptionVo;
import com.centerser.backend.entity.role.Role;
import com.centerser.backend.service.RoleService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 角色管理接口
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Tag(name = "角色管理", description = "角色管理接口")
@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * 角色列表
     * 
     * @param current  当前页
     * @param size     每页大小
     * @param roleName 角色名称
     * @return 角色列表
     */
    @OperationLogAnnotation(
        module = "角色管理", 
        type = "QUERY", 
        description = "查询角色列表",
        saveParam = true,
        saveResult = false
    )
    @Operation(summary = "角色列表", description = "分页查询角色列表")
    @GetMapping
    public ApiResult<Page<Role>> page(
            @Schema(description = "当前页") @RequestParam(value = "current", defaultValue = "1") Long current,
            @Schema(description = "每页大小") @RequestParam(value = "size", defaultValue = "10") Long size,
            @Schema(description = "角色名称") @RequestParam(value = "roleName") String roleName) {
        Page<Role> page = roleService.page(current, size, roleName);
        return ApiResult.success(page);
    }

    /**
     * 角色详情
     * 
     * @param roleId 角色ID
     * @return 角色信息
     */
    @Operation(summary = "角色详情", description = "根据ID查询角色信息")
    @GetMapping("{roleId}")
    public ApiResult<Role> findRole(@Schema(description = "角色ID") @PathVariable("roleId") Long roleId) {
        Role role = roleService.findRole(roleId);
        if (role == null) {
            return ApiResult.error("角色不存在");
        }
        return ApiResult.success(role);
    }

    /**
     * 创建角色
     * 
     * @param role 角色信息
     * @return 是否成功
     */
    @Operation(summary = "创建角色", description = "创建新角色")
    @PostMapping
    @OperationLogAnnotation(
        module = "角色管理", 
        type = "ADD", 
        description = "创建角色",
        saveParam = true,
        saveResult = false
    )
    public ApiResult<Void> saveRole(@Schema(description = "角色信息") @RequestBody Role role) {
        Role existingRole = roleService.getRole(role.getRoleCode());
        if (existingRole != null) {
            return ApiResult.error("角色编码已存在");
        }
        Boolean saved = roleService.saveRole(role, role.getPermissionIds());
        if (!saved) {
            return ApiResult.error("角色保存失败");
        }
        return ApiResult.success();
    }

    /**
     * 更新角色
     * 
     * @param role 角色信息
     * @return 是否成功
     */
    @Operation(summary = "更新角色", description = "更新角色信息")
    @PutMapping
    @OperationLogAnnotation(
        module = "角色管理", 
        type = "UPDATE", 
        description = "更新角色",
        saveParam = true,
        saveResult = false
    )
    public ApiResult<Void> updateRole(@Schema(description = "角色信息") @RequestBody Role role) {
        Role existingRole = roleService.findRole(role.getId());
        if (existingRole == null) {
            return ApiResult.error("角色不存在");
        }
        Boolean updated = roleService.updateRole(role, role.getPermissionIds());
        if (!updated) {
            return ApiResult.error("角色更新失败");
        }
        return ApiResult.success();
    }

    /**
     * 删除角色
     * 
     * @param roleId 角色ID
     * @return 是否成功
     */
    @Operation(summary = "删除角色", description = "删除指定角色")
    @DeleteMapping("{roleId}")
    @OperationLogAnnotation(
        module = "角色管理", 
        type = "DELETE", 
        description = "删除角色",
        saveParam = true,
        saveResult = false
    )
    public ApiResult<Void> deleteRole(@Schema(description = "角色ID") @PathVariable("roleId") Long roleId) {
        Role existingRole = roleService.findRole(roleId);
        if (existingRole == null) {
            return ApiResult.error("角色不存在");
        }
        Boolean deleted = roleService.deleteRole(roleId);
        if (!deleted) {
            return ApiResult.error("角色存在引用，无法删除");
        }
        return ApiResult.success();
    }

    /**
     * 获取角色下拉选项列表（label=角色名，value=角色ID）
     *
     * @param keyword 关键字（模糊匹配角色名称 role_name），可选；为空则返回全部
     * @return 角色选项列表
     */
    @Operation(summary = "角色选项列表", description = "获取角色下拉选项列表（label=角色名，value=角色ID），支持关键字模糊匹配")
    @OperationLogAnnotation(
        module = "角色管理",
        type = "QUERY",
        description = "获取角色下拉选项列表",
        saveParam = true,
        saveResult = false
    )
    @GetMapping("/options")
    public ApiResult<java.util.List<OptionVo>> options(
            @Schema(description = "角色名称关键字（模糊）") @RequestParam(value = "keyword", required = false) String keyword) {
        return ApiResult.success(roleService.listRoleOptions(keyword));
    }
}
