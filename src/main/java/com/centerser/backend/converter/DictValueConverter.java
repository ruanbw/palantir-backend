package com.centerser.backend.converter;

import com.centerser.backend.entity.dictvalue.DictValue;
import com.centerser.backend.entity.dictvalue.dto.SaveDictValueDto;
import com.centerser.backend.entity.dictvalue.dto.UpdateDictValueDto;
import com.centerser.backend.entity.dictvalue.vo.DictOptionVo;
import com.centerser.backend.entity.dictvalue.vo.DictValueDetailVo;
import com.centerser.backend.entity.dictvalue.vo.DictValuePageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 字典项转换器
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Mapper
public interface DictValueConverter {

    DictValueConverter INSTANCE = Mappers.getMapper(DictValueConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    DictValue toDictValue(SaveDictValueDto dto);

    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    DictValue toDictValue(UpdateDictValueDto dto);

    DictValueDetailVo toDetailVo(DictValue entity);

    DictValuePageVo toPageVo(DictValue entity);

    List<DictValuePageVo> toPageVoList(List<DictValue> list);

    @Mapping(source = "dictLabel", target = "label")
    @Mapping(source = "dictValue", target = "value")
    DictOptionVo toOptionVo(DictValue entity);

    List<DictOptionVo> toOptionVoList(List<DictValue> list);
}
