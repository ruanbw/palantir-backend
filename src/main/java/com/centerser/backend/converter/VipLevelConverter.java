package com.centerser.backend.converter;

import com.centerser.backend.entity.viplevel.VipLevel;
import com.centerser.backend.entity.viplevel.dto.SaveVipLevelDto;
import com.centerser.backend.entity.viplevel.dto.UpdateVipLevelDto;
import com.centerser.backend.entity.viplevel.vo.VipLevelDetailVo;
import com.centerser.backend.entity.viplevel.vo.VipLevelPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * VIP等级转换器
 */
@Mapper
public interface VipLevelConverter {

    VipLevelConverter INSTANCE = Mappers.getMapper(VipLevelConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    VipLevel toVipLevel(SaveVipLevelDto dto);

    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    VipLevel toVipLevel(UpdateVipLevelDto dto);

    VipLevelDetailVo toDetailVo(VipLevel entity);

    List<VipLevelDetailVo> toDetailVoList(List<VipLevel> list);

    VipLevelPageVo toPageVo(VipLevel entity);

    List<VipLevelPageVo> toPageVoList(List<VipLevel> list);
}

