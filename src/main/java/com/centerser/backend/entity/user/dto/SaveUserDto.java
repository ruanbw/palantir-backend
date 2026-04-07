package com.centerser.backend.entity.user.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import com.centerser.backend.entity.user.UserType;

/**
 * 保存用户请求实体
 * @author rbw
 * @since 2026-01-14
 */
@Data
public class SaveUserDto {

    /**
     * 头像
     */
    private String avatar;

    /**
     * 真实姓名
     */
    private String nickName;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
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
     * 用户类型：system（系统用户）, agent（代理用户）；不传默认 system
     */
    private UserType type;

    /**
     * 权限码列表（代理用户使用）
     */
    private List<String> permissionCodes;
}
