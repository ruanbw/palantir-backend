package com.centerser.backend.config.satoken;

import cn.dev33.satoken.stp.StpInterface;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sa-Token 自定义 StpInterface 实现
 *
 * @author rbw
 * @since 2026-01-14
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    /**
     * 返回当前账号的权限编码列表
     * @param loginId  账号id
     * @param loginType 登陆类型
     * @return 权限编码列表（返回空列表，不校验权限）
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 权限模块已移除，返回空列表
        return List.of();
    }

    /**
     * 返回一个账号所拥有的角色标识集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        // 权限模块已移除，返回空列表
        return List.of();
    }
}
