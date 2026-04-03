package com.centerser.backend.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.operation_log.OperationLogEntity;

/**
 * 操作日志Mapper接口
 * 
 * @author rbw
 * @since 2026-01-30
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLogEntity> {
    
}
