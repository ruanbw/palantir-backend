package com.palantir.backend.service;

import com.palantir.backend.entity.common.DashboardStatsVo;

public interface DashboardStatsService {

    DashboardStatsVo getTodayStats();
}

