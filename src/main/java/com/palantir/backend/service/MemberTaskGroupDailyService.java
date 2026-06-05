package com.palantir.backend.service;

import java.time.LocalDate;

/**
 * 会员每日任务组完成统计服务
 */
public interface MemberTaskGroupDailyService {

    /**
     * 完成一组任务后，递增当天完成任务组数。
     */
    void incrCompletedGroups(Long memberId, LocalDate statDate);

    /**
     * 查询某会员某天完成的任务组数。
     */
    int getCompletedGroups(Long memberId, LocalDate statDate);
}
