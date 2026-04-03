package com.centerser.backend.service;

import com.centerser.backend.entity.common.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.OptionVo;
import com.centerser.backend.entity.role.Role;

import java.util.List;

/**
 * 角色服务
 * 
 * @author rbw
 * @since 2026-01-14
 */
public interface RoleService extends IService<Role> {

    /**
     * 分页查询角色列表
     * 
     * @param current  当前页
     * @param size     每页大小
     * @param roleName 角色名称
     * @return 角色列表
     */
    Page<Role> page(Long current, Long size, String roleName);

    /**
     * 查询角色信息
     * 
     * @param roleId 角色ID
     * @return 角色信息
     */
    Role findRole(Long roleId);

    /**
     * 根据角色编码查询角色
     * 
     * @param roleCode 角色编码
     * @return 角色
     */
    Role getRole(String roleCode);

    /**
     * 保存角色
     * 
     * @param role 角色
     * @return 是否成功
     */
    Boolean saveRole(Role role);

    /**
     * 保存角色并绑定权限
     * 
     * @param role          角色
     * @param permissionIds 权限ID列表
     * @return 是否成功
     */
    Boolean saveRole(Role role, List<Long> permissionIds);

    /**
     * 更新角色
     * 
     * @param role 角色
     * @return 是否成功
     */
    Boolean updateRole(Role role);

    /**
     * 更新角色并同步权限绑定
     * 
     * @param role          角色
     * @param permissionIds 权限ID列表
     * @return 是否成功
     */
    Boolean updateRole(Role role, List<Long> permissionIds);

    /**
     * 删除角色
     * 
     * @param roleId 角色ID
     * @return 是否成功
     */
    Boolean deleteRole(Long roleId);

    /**
     * 根据用户ID查询角色编码列表
     * 
     * @param userId 用户ID
     * @return 角色编码列表
     */
    List<String> listRoleCodesByUserId(Long userId);

    /**
     * 根据用户ID查询角色id列表
     * 
     * @param userId 用户ID
     * @return 角色id列表
     */
    List<Long> listRoleIdsByUserId(Long userId);

    /**
     * 角色下拉选项列表（label=角色名，value=角色ID），支持关键字模糊匹配角色名称
     *
     * @param keyword 关键字（模糊匹配 role_name），可选；为空则返回全部
     * @return 选项列表，不存在返回空列表
     */
    List<OptionVo> listRoleOptions(String keyword);
}
