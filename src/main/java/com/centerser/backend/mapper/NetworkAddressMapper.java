package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.network_address.NetworkAddress;
import org.apache.ibatis.annotations.Mapper;

/**
 * 网络地址Mapper接口
 */
@Mapper
public interface NetworkAddressMapper extends BaseMapper<NetworkAddress> {
}

