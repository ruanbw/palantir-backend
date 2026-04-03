package com.centerser.backend.entity.role;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.centerser.backend.entity.common.BaseEntity;

import java.util.List;

/**
 * 角色实体
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_role")
public class Role extends BaseEntity {
    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色代码
     */
    private String roleCode;

    /**
     * 描述
     */
    private String description;

    /**
     * 权限ID列表
     */
    @TableField(exist = false)
    private List<Long> permissionIds;
}
