package com.centerser.backend.config.satoken;

import cn.dev33.satoken.stp.StpLogic;

/**
 * 前台会员体系（与后台 {@link cn.dev33.satoken.stp.StpUtil} 隔离，loginType = member）
 */
public final class StpMemberUtil {

    private StpMemberUtil() {}

    public static final StpLogic STP_MEMBER = new StpLogic("member");
}
