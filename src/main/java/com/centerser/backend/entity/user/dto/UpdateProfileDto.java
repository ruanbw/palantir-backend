package com.centerser.backend.entity.user.dto;

import lombok.Data;

/**
 * 更新个人资料请求实体
 * @author rbw
 * @since 2026-01-14
 */
@Data
public class UpdateProfileDto {

    /**
     * 头像
     */
    private String avatar;

    /**
     * 真实姓名
     */
    private String nickName;

    /**
     * 手机号
     */
    private String mobile;
    
    /**
     * 备注
     */
    private String remark;
}

