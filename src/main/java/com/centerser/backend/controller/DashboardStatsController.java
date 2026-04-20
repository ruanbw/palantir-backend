package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.DashboardStatsVo;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.service.DashboardStatsService;
import com.centerser.backend.utils.AgentScopeHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台首页统计（仪表盘）
 */
@RestController
@RequestMapping("/dashboard-stats")
@Tag(name = "后台首页统计", description = "后台首页统计卡片数据")
public class DashboardStatsController {

    private final DashboardStatsService dashboardStatsService;

    public DashboardStatsController(DashboardStatsService dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
    }

    @GetMapping
    @Operation(summary = "后台首页统计信息", description = "按服务器时区自然日统计（formal 账号）")
    @OperationLogAnnotation(module = "后台首页统计", type = "QUERY", description = "查询后台首页统计信息")
    public ApiResult<DashboardStatsVo> getTodayStats() {
        User currentUser = AgentScopeHelper.getCurrentUser();
        if (currentUser != null && currentUser.getType() == UserType.agent) {
            return ApiResult.error("无权限访问");
        }
        return ApiResult.success(dashboardStatsService.getTodayStats());
    }
}

