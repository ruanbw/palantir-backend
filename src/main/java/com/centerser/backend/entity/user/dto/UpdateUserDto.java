package com.centerser.backend.entity.user.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

import com.centerser.backend.entity.user.UserStatus;
import com.centerser.backend.entity.user.UserType;

/**
 * 更新用户请求实体
 * @author rbw
 * @since 2026-01-14
 */
@Data
public class UpdateUserDto {
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long id;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 真实姓名
     */
    private String nickName;

    /**
     * 密码
     */
    private String password;
    
    /**
     * 手机号
     */
    private String mobile;
    
    /**
     * 备注
     */
    private String remark;

    /**
     * 状态
     */
    @NotNull(message = "状态不能为空")
    private UserStatus status;

    /**
     * 用户类型：system（系统用户）, agent（代理用户）；不传则不修改
     */
    private UserType type;

    /**
     * 权限码列表（代理用户使用）
     */
    private List<String> permissionCodes;
}
