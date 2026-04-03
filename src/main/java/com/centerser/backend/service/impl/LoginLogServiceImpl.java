package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.entity.login_log.LoginLogEntity;
import com.centerser.backend.mapper.LoginLogMapper;
import com.centerser.backend.service.LoginLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 登录日志Service实现类
 */
@Service
@Slf4j
public class LoginLogServiceImpl extends ServiceImpl<LoginLogMapper, LoginLogEntity> implements LoginLogService {

    @Override
    public void recordLogin(Long memberId, String clientIp, String userAgent) {
        if (memberId == null) {
            return;
        }

        LoginLogEntity entity = new LoginLogEntity();
        entity.setMemberId(memberId);

        if (StringUtils.isNotBlank(clientIp)) {
            entity.setIp(StringUtils.left(clientIp, 64));
        }
        if (StringUtils.isNotBlank(userAgent)) {
            entity.setUserAgent(StringUtils.left(userAgent, 512));
        }

        // 显式设置，避免 MyBatis 插入时字段为 null 导致默认值失效
        entity.setCreateAt(LocalDateTime.now());
        entity.setUpdateAt(LocalDateTime.now());

        try {
            this.save(entity);
        } catch (Exception e) {
            // 登录失败不应因为日志落库失败影响主流程
            log.warn("记录登录日志失败，memberId={}", memberId, e);
        }
    }
}

