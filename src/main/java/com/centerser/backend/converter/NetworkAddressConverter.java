package com.centerser.backend.converter;

import com.centerser.backend.entity.network_address.NetworkAddress;
import com.centerser.backend.entity.network_address.dto.SaveNetworkAddressDto;
import com.centerser.backend.entity.network_address.dto.UpdateNetworkAddressDto;
import com.centerser.backend.entity.network_address.vo.NetworkAddressDetailVo;
import com.centerser.backend.entity.network_address.vo.NetworkAddressPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 网络地址转换器
 */
@Mapper
public interface NetworkAddressConverter {

    NetworkAddressConverter INSTANCE = Mappers.getMapper(NetworkAddressConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    NetworkAddress toEntity(SaveNetworkAddressDto dto);

    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    NetworkAddress toEntity(UpdateNetworkAddressDto dto);

    NetworkAddressDetailVo toDetailVo(NetworkAddress entity);

    NetworkAddressPageVo toPageVo(NetworkAddress entity);

    List<NetworkAddressPageVo> toPageVoList(List<NetworkAddress> list);
}

