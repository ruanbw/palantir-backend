package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.network_address.NetworkAddress;
import com.centerser.backend.entity.network_address.vo.NetworkAddressPageVo;

public interface NetworkAddressService extends IService<NetworkAddress> {

    /**
     * 创建网络地址
     *
     * @param entity 实体
     * @return 创建成功返回实体，失败返回 null
     */
    NetworkAddress createNetworkAddress(NetworkAddress entity);

    /**
     * 分页查询网络地址列表
     *
     * @param current 当前页
     * @param size    每页条数
     * @param network network（模糊，可选）
     * @param address address（模糊，可选）
     * @return 分页结果
     */
    Page<NetworkAddressPageVo> pageNetworkAddresses(Long current, Long size, String network, String address);
}

