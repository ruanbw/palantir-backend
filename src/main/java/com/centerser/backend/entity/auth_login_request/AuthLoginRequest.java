package com.centerser.backend.entity.auth_login_request;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 代理登录审核请求
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_auth_login_request")
public class AuthLoginRequest extends BaseEntity {
    /** 前端轮询用的请求ID（随机字符串） */
    private String requestId;

    /** 目标用户ID（系统用户表 t_user.id） */
    private Long userId;

    /** 用户名（冗余字段，便于列表展示） */
    private String username;

    /** 登录类型：SYSTEM / AGENT（目前仅 AGENT 会进入审核） */
    private String loginType;

    /** 状态：pending / allowed / denied / consumed */
    private AuthLoginRequestStatus status;

    /** 拒绝原因/提示信息 */
    private String message;

    /** 发起登录的 IP */
    private String ip;

    /** 发起登录的 UA */
    private String userAgent;
}

