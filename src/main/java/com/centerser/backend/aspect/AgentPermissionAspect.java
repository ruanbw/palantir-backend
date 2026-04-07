package com.centerser.backend.aspect;

import com.centerser.backend.annotation.RequireAgentPermission;
import com.centerser.backend.constant.SaSessionConstant;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import cn.dev33.satoken.stp.StpUtil;

import java.util.List;

/**
 * 代理权限校验切面
 * <p>
 * 拦截带有 @RequireAgentPermission 注解的方法，进行权限校验：
 * <ul>
 *     <li>系统用户（system）-> 拥有全部权限，直接放行</li>
 *     <li>代理用户（agent）-> 检查 permissionCodes 是否包含所需权限码</li>
 * </ul>
 * </p>
 *
 * @author rbw
 * @since 2026-04-07
 */
@Aspect
@Component
@Slf4j
public class AgentPermissionAspect {

    private static final String PERMISSION_DENIED_MSG = "无权限执行此操作";

    @Around("@annotation(requireAgentPermission)")
    public Object around(ProceedingJoinPoint joinPoint, RequireAgentPermission requireAgentPermission) throws Throwable {
        String requiredPermission = requireAgentPermission.value();

        // 从 Sa-Token session 获取当前用户
        User currentUser = null;
        try {
            currentUser = (User) StpUtil.getSession().get(SaSessionConstant.CURRENT_USER);
        } catch (Exception e) {
            log.warn("获取当前用户失败", e);
            throw new SecurityException("获取用户信息失败，请重新登录");
        }

        if (currentUser == null) {
            throw new SecurityException("用户未登录");
        }

        // 获取用户类型
        UserType userType = currentUser.getType();

        // 用户类型为空，拒绝访问
        if (userType == null) {
            log.warn("用户 [{}] 类型为空", currentUser.getUsername());
            throw new SecurityException("用户类型异常");
        }

        // 系统用户拥有全部权限，直接放行
        if (userType == UserType.system) {
            return joinPoint.proceed();
        }

        // 代理用户需要检查权限码
        if (userType == UserType.agent) {
            List<String> permissionCodes = currentUser.getPermissionCodes();

            // 检查是否拥有所需权限
            if (permissionCodes == null || !permissionCodes.contains(requiredPermission)) {
                log.warn("代理用户 [{}] 缺少权限: {}", currentUser.getUsername(), requiredPermission);
                throw new SecurityException(PERMISSION_DENIED_MSG);
            }

            return joinPoint.proceed();
        }

        // 其他类型的用户拒绝访问
        throw new SecurityException(PERMISSION_DENIED_MSG);
    }
}
