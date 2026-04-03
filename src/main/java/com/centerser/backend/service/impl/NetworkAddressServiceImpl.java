package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.NetworkAddressConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.network_address.NetworkAddress;
import com.centerser.backend.entity.network_address.vo.NetworkAddressPageVo;
import com.centerser.backend.mapper.NetworkAddressMapper;
import com.centerser.backend.service.NetworkAddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class NetworkAddressServiceImpl extends ServiceImpl<NetworkAddressMapper, NetworkAddress>
        implements NetworkAddressService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NetworkAddress createNetworkAddress(NetworkAddress entity) {
        if (entity == null) {
            return null;
        }
        if (!this.save(entity)) {
            return null;
        }
        return entity;
    }

    @Override
    public Page<NetworkAddressPageVo> pageNetworkAddresses(Long current, Long size, String network, String address) {
        Page<NetworkAddress> page = new Page<>(current, size);
        QueryWrapper<NetworkAddress> q = new QueryWrapper<>();
        q.like(network != null && !network.isBlank(), "network", network);
        q.like(address != null && !address.isBlank(), "address", address);
        q.orderByDesc("create_at");

        Page<NetworkAddress> result = this.page(page, q);
        List<NetworkAddress> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }

        List<NetworkAddressPageVo> voList = NetworkAddressConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }
}

