package com.centerser.backend.entity.login_log;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录日志实体（会员登录使用）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_login_log")
public class LoginLogEntity extends BaseEntity {

    /**
     * 登录会员ID（t_member.id）
     */
    private Long memberId;

    /**
     * 登录IP
     */
    private String ip;

    /**
     * User-Agent
     */
    private String userAgent;
}

