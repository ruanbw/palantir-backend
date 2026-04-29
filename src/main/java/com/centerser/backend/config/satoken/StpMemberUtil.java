package com.centerser.backend.config.satoken;

import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.stp.StpLogic;

/**
 * 前台会员体系（与后台 {@link cn.dev33.satoken.stp.StpUtil} 隔离，loginType = member）
 */
public final class StpMemberUtil {

    private StpMemberUtil() {}

    public static final StpLogic STP_MEMBER;

    static {
        STP_MEMBER = new StpLogic("member");
        // 独立 token-name，避免与后台 StpUtil 的 cookie/header 冲突
        SaTokenConfig memberConfig = new SaTokenConfig();
        memberConfig.setTokenName("satoken_member");
        memberConfig.setIsConcurrent(false);
        STP_MEMBER.setConfig(memberConfig);
    }
}
