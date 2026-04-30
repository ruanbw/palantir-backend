package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.vo.MemberTaskProgressVo;
import com.centerser.backend.entity.public_config.PublicConfig;
import com.centerser.backend.entity.viplevel.VipLevelEnum;
import com.centerser.backend.mapper.MemberMapper;
import com.centerser.backend.service.MemberTaskService;
import com.centerser.backend.service.PublicConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Slf4j
@Service
public class MemberTaskServiceImpl implements MemberTaskService {

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private PublicConfigService publicConfigService;

    @Override
    public MemberTaskProgressVo getTaskProgress(Long memberId) {
        MemberTaskProgressVo vo = new MemberTaskProgressVo();

        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            return vo;
        }

        // 设置VIP等级信息
        Long vipLevelId = member.getVipLevel();
        vo.setVipLevel(vipLevelId);

        VipLevelEnum vipLevel = VipLevelEnum.getById(vipLevelId);
        if (vipLevel != null) {
            vo.setVipLevelLabel(vipLevel.getLevelLabel());
            vo.setVipLevelRemark(vipLevel.getRemark());
        }

        // 获取任务配置
        PublicConfig config = publicConfigService.get();
        String tier = (vipLevel != null) ? vipLevel.getTier() : null;
        long totalTasks = (config != null && tier != null) ? config.getTaskByTier(tier) : 0L;
        vo.setTotalTasks(totalTasks);

        // 设置已完成任务数
        Integer completedTasks = member.getCompletedTasks();
        if (completedTasks == null) {
            completedTasks = 0;
        }
        vo.setCompletedTasks(completedTasks);

        // 计算进度百分比
        if (totalTasks > 0) {
            BigDecimal pct = BigDecimal.valueOf(completedTasks)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalTasks), 2, RoundingMode.HALF_UP);
            vo.setTaskProgressPercent(pct.toPlainString());
        } else {
            vo.setTaskProgressPercent("0.00");
        }

        // 设置已完成任务组数
        Integer completedTaskGroups = member.getCompletedTaskGroups();
        vo.setCompletedTaskGroups(completedTaskGroups != null ? completedTaskGroups : 0);

        // 判断是否可以优化
        BigDecimal availableBalance = member.getAvailableBalance();
        if (availableBalance == null) {
            availableBalance = BigDecimal.ZERO;
        }

        boolean isNewUserFirstDay = member.getCreateAt() != null
                && member.getCreateAt().toLocalDate().equals(java.time.LocalDateTime.now(java.time.ZoneOffset.UTC).toLocalDate());
        BigDecimal minBalance = isNewUserFirstDay ? new BigDecimal("50") : new BigDecimal("100");

        boolean canOptimize = true;
        String cannotReason = null;

        if (Boolean.TRUE.equals(member.getTaskForbidden())) {
            canOptimize = false;
            cannotReason = "Task is forbidden, please contact customer service";
        } else if (availableBalance.compareTo(minBalance) < 0) {
            canOptimize = false;
            cannotReason = "Insufficient balance (minimum " + minBalance.toPlainString() + " required)";
        } else if (totalTasks > 0 && completedTasks >= totalTasks) {
            canOptimize = false;
            cannotReason = "Task progress 100%, please contact customer service to reset";
        } else if (totalTasks == 0) {
            canOptimize = false;
            cannotReason = "No tasks configured for current VIP level";
        }

        vo.setCanOptimize(canOptimize);
        vo.setCannotOptimizeReason(cannotReason);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetTaskProgress(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("Member not found");
        }

        Integer completedTasks = member.getCompletedTasks();
        if (completedTasks == null || completedTasks == 0) {
            throw new RuntimeException("No active task in progress, no need to reset");
        }

        // 重置任务进度
        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.eq(Member::getId, memberId);
        uw.set(Member::getCompletedTasks, 0);
        uw.set(Member::getUpdateAt, LocalDateTime.now());

        if (memberMapper.update(null, uw) == 0) {
            throw new RuntimeException("Failed to reset task progress");
        }

        log.info("会员[{}]任务进度已重置", memberId);
    }

    @Override
    public boolean hasCompletedTaskGroup(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            return false;
        }

        Integer completedTaskGroups = member.getCompletedTaskGroups();
        return completedTaskGroups != null && completedTaskGroups > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTaskProgress(Long memberId, Integer taskCount) {
        if (taskCount == null || taskCount <= 0) {
            return;
        }

        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("Member not found");
        }

        // 获取任务配置
        PublicConfig config = publicConfigService.get();
        VipLevelEnum vipLevel = VipLevelEnum.getById(member.getVipLevel());
        String tier = (vipLevel != null) ? vipLevel.getTier() : null;
        long totalTasks = (config != null && tier != null) ? config.getTaskByTier(tier) : 0L;

        Integer currentCompleted = member.getCompletedTasks();
        if (currentCompleted == null) {
            currentCompleted = 0;
        }

        Integer currentTaskGroups = member.getCompletedTaskGroups();
        if (currentTaskGroups == null) {
            currentTaskGroups = 0;
        }

        // 计算新的已完成任务数
        int newCompleted = currentCompleted + taskCount;
        int newTaskGroups = currentTaskGroups;

        // 检查是否完成任务组
        if (totalTasks > 0 && newCompleted >= totalTasks) {
            newTaskGroups++;
            // 不再自动清零 completedTasks，保持完成状态
            // 会员需通过重置API手动重置后才能继续优化
        }

        // 更新会员任务进度（使用数据库原子递增，防止并发多加）
        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.eq(Member::getId, memberId);
        uw.eq(Member::getCompletedTasks, currentCompleted);
        uw.setSql("completed_tasks = completed_tasks + " + taskCount);
        if (newTaskGroups > currentTaskGroups) {
            uw.setSql("completed_task_groups = completed_task_groups + 1");
        }
        uw.set(Member::getUpdateAt, LocalDateTime.now());

        if (memberMapper.update(null, uw) == 0) {
            throw new RuntimeException("Failed to update task progress (concurrent conflict)");
        }

        log.info("会员[{}]任务进度更新：completedTasks={}, completedTaskGroups={}",
                memberId, newCompleted, newTaskGroups);
    }
}
