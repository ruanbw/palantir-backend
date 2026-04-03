package com.centerser.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 应用配置信息
 */
@Data
@Component
@ConfigurationProperties(prefix = "application-config")
public class ApplicationConfiguration {
    /**
     * 超级管理员账号名
     */
    private String superAdmin;

    /**
     * 超级管理员角色代码
     */
    private String superAdminRoleCode;
}
