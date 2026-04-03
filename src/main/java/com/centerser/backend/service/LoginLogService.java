package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.login_log.LoginLogEntity;

/**
 * 登录日志服务
 */
public interface LoginLogService extends IService<LoginLogEntity> {

    /**
     * 记录登录成功日志
     *
     * @param memberId 登录会员ID
     * @param clientIp 客户端IP
     * @param userAgent User-Agent
     */
    void recordLogin(Long memberId, String clientIp, String userAgent);
}

