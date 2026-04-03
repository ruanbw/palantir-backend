package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.customer_service_link.CustomerServiceLink;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客服链接 Mapper
 */
@Mapper
public interface CustomerServiceLinkMapper extends BaseMapper<CustomerServiceLink> {
}
