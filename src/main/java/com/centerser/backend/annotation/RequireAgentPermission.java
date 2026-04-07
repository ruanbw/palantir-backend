package com.centerser.backend.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 代理权限校验注解
 * <p>
 * 用于标注需要代理权限校验的方法。
 * 系统用户（system）拥有全部权限，代理用户（agent）需要检查 permissionCodes 是否包含所需权限码。
 * </p>
 *
 * @author rbw
 * @since 2026-04-07
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAgentPermission {
    /**
     * 权限码
     *
     * @return 权限码字符串
     */
    String value();
}
