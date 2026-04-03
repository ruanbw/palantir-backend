package com.centerser.backend.constant;

/**
 * Sa-Token 会话常量
 * 
 * @author rbw
 * @since 2026-01-14
 */
public class SaSessionConstant {
    public static final String CURRENT_USER = "user";

    /** 当前登录会员（前台），仅存 Session，不含密码等敏感字段处理在写入前完成 */
    public static final String CURRENT_MEMBER = "member";
}
