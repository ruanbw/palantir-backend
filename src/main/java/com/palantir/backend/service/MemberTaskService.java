package com.palantir.backend.service;

import com.palantir.backend.entity.member.vo.MemberTaskProgressVo;

/**
 * 会员任务服务接口
 */
public interface MemberTaskService {

    /**
     * 获取会员任务进度（内部使用，供OptimizationService调用）
     *
     * @param memberId 会员ID
     * @return 任务进度VO
     */
    MemberTaskProgressVo getTaskProgress(Long memberId);

    /**
     * 重置任务进度（从0开始）
     * 条件：当前周期已完成任务数>0（包括已达到100%的情况）
     *
     * @param memberId 会员ID
     */
    void resetTaskProgress(Long memberId);

    /**
     * 检查会员是否历史累计完成过至少一组任务。
     *
     * 注意：提现校验不再使用该方法；提现改为判断每日任务组完成数。
     *
     * @param memberId 会员ID
     * @return 是否完成过至少一组任务
     */
    boolean hasCompletedTaskGroup(Long memberId);

    /**
     * 完成任务后更新进度（内部使用）
     * 当completedTasks达到totalTasks时，completedTaskGroups++，completedTasks保持不变（不自动清零）
     * 会员需通过重置API手动清零后才能继续优化
     *
     * @param memberId  会员ID
     * @param taskCount 完成任务数量
     */
    void updateTaskProgress(Long memberId, Integer taskCount);
}
