package com.centerser.backend.service;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.operation_log.OperationLogEntity;
import com.centerser.backend.entity.operation_log.vo.OperationLogDetailVo;
import com.centerser.backend.entity.operation_log.vo.OperationLogPageVo;

/**
 * 操作日志服务接口
 *
 * @author rbw
 * @since 2026-01-30
 */
public interface OperationLogService extends IService<OperationLogEntity> {

    /**
     * 根据ID查询操作日志详情
     *
     * @param id 操作日志ID
     * @return 详情VO，不存在时返回 null
     */
    OperationLogDetailVo getDetail(Long id);

    /**
     * 分页查询操作日志
     *
     * @param current   当前页
     * @param size      每页条数
     * @param module    操作模块（可选，模糊）
     * @param type      操作类型（可选，模糊）
     * @param username  用户名（可选，模糊）
     * @param status    状态（可选，0失败 1成功）
     * @param startTime 开始时间（可选）
     * @param endTime   结束时间（可选）
     * @return 分页结果
     */
    Page<OperationLogPageVo> page(Long current, Long size, String module, String type, String username,
            Integer status, LocalDateTime startTime, LocalDateTime endTime);
}
