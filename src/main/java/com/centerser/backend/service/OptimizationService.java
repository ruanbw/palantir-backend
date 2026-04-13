package com.centerser.backend.service;

import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.optimization.dto.SubmitOptimizationDto;
import com.centerser.backend.entity.optimization.vo.OptimizationRecordVo;
/**
 * 优化服务接口
 */
public interface OptimizationService {

    /**
     * 创建优化记录（随机选择商品，扣除余额）
     *
     * @param memberId 会员ID
     * @return 优化记录VO
     */
    OptimizationRecordVo createOptimization(Long memberId);

    /**
     * 提交优化完成（增加任务佣金，返还商品金额）
     *
     * @param memberId 会员ID
     * @param dto      提交优化DTO
     * @return 优化记录VO
     */
    OptimizationRecordVo submitOptimization(Long memberId, SubmitOptimizationDto dto);

    /**
     * 分页查询会员优化记录
     *
     * @param memberId 会员ID
     * @param current  当前页
     * @param size     每页大小
     * @param status   状态筛选
     * @return 分页结果
     */
    Page<OptimizationRecordVo> pageOptimizations(Long memberId, Long current, Long size, String status);

    /**
     * 根据会员ID分页查询优化记录（无状态筛选，用于后台账变展示）
     *
     * @param memberId 会员ID
     * @param current  当前页
     * @param size     每页大小
     * @return 分页结果
     */
    Page<OptimizationRecordVo> pageByMemberId(Long memberId, Long current, Long size);

    /**
     * 重置任务进度（从0开始）
     * 条件：当前周期已完成任务数>0（包括已达到100%的情况）
     *
     * @param memberId 会员ID
     */
    void resetTaskProgress(Long memberId);
}
