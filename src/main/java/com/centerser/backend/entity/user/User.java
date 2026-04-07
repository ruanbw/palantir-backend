package com.centerser.backend.entity.user;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.centerser.backend.entity.common.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 用户实体
 * @author rbw
 * @since 2026-01-14
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName(value = "t_user", autoResultMap = true)
public class User extends BaseEntity {
    /**
     * 头像
     */
    private String avatar;

    /**
     * 真实姓名
     */
    private String nickName = "新用户";

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 用户状态normal（正常）, frozen（冻结）, deleted（删除）默认为 normal
     */
    private UserStatus status;

    /**
     * 用户类型：system（系统用户）, agent（代理用户）；默认为 system
     */
    private UserType type = UserType.system;

    /**
     * 备注
     */
    private String remark;

    /**
     * 权限码列表（代理用户使用）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> permissionCodes;
}
