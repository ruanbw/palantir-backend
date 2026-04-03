package com.centerser.backend.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.OperationLogConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.operation_log.OperationLogEntity;
import com.centerser.backend.entity.operation_log.vo.OperationLogDetailVo;
import com.centerser.backend.entity.operation_log.vo.OperationLogPageVo;
import com.centerser.backend.mapper.OperationLogMapper;
import com.centerser.backend.service.OperationLogService;

/**
 * 操作日志Service实现类
 *
 * @author rbw
 * @since 2026-01-30
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLogEntity> implements OperationLogService {

    private final OperationLogConverter operationLogConverter;

    public OperationLogServiceImpl(OperationLogConverter operationLogConverter) {
        this.operationLogConverter = operationLogConverter;
    }

    @Override
    public OperationLogDetailVo getDetail(Long id) {
        OperationLogEntity entity = this.getById(id);
        return entity == null ? null : operationLogConverter.toDetailVo(entity);
    }

    @Override
    public Page<OperationLogPageVo> page(Long current, Long size, String module, String type, String username,
            Integer status, LocalDateTime startTime, LocalDateTime endTime) {
        Page<OperationLogEntity> pageParam = new Page<>(current, size);
        LambdaQueryWrapper<OperationLogEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(module), OperationLogEntity::getModule, module)
                .like(StringUtils.isNotBlank(type), OperationLogEntity::getType, type)
                .like(StringUtils.isNotBlank(username), OperationLogEntity::getUsername, username)
                .eq(status != null, OperationLogEntity::getStatus, status)
                .ge(startTime != null, OperationLogEntity::getCreateTime, startTime)
                .le(endTime != null, OperationLogEntity::getCreateTime, endTime)
                .orderByDesc(OperationLogEntity::getCreateTime);
        Page<OperationLogEntity> result = this.page(pageParam, wrapper);
        List<OperationLogEntity> records = result.getRecords();
        if (records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }
        List<OperationLogPageVo> voList = operationLogConverter.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }
}
