package com.centerser.backend.converter;

import com.centerser.backend.entity.dict.Dict;
import com.centerser.backend.entity.dict.dto.SaveDictDto;
import com.centerser.backend.entity.dict.dto.UpdateDictDto;
import com.centerser.backend.entity.dict.vo.DictDetailVo;
import com.centerser.backend.entity.dict.vo.DictPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 字典类型转换器
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Mapper
public interface DictConverter {

    DictConverter INSTANCE = Mappers.getMapper(DictConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    Dict toDict(SaveDictDto dto);

    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    Dict toDict(UpdateDictDto dto);

    DictDetailVo toDetailVo(Dict dict);

    List<DictPageVo> toPageVoList(List<Dict> list);
}
