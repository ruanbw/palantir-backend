package com.centerser.backend.converter;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.centerser.backend.entity.operation_log.OperationLogEntity;
import com.centerser.backend.entity.operation_log.vo.OperationLogDetailVo;
import com.centerser.backend.entity.operation_log.vo.OperationLogPageVo;

/**
 * 操作日志转换器
 *
 * @author rbw
 * @since 2026-01-30
 */
@Mapper(componentModel = "spring")
public interface OperationLogConverter {

    OperationLogConverter INSTANCE = Mappers.getMapper(OperationLogConverter.class);

    OperationLogPageVo toPageVo(OperationLogEntity entity);

    OperationLogDetailVo toDetailVo(OperationLogEntity entity);

    List<OperationLogPageVo> toPageVoList(List<OperationLogEntity> list);
}
