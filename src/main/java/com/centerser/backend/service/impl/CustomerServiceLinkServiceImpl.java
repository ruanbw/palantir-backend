package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.CustomerServiceLinkConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.customer_service_link.CustomerServiceLink;
import com.centerser.backend.entity.customer_service_link.vo.CustomerServiceLinkPageVo;
import com.centerser.backend.mapper.CustomerServiceLinkMapper;
import com.centerser.backend.service.CustomerServiceLinkService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerServiceLinkServiceImpl extends ServiceImpl<CustomerServiceLinkMapper, CustomerServiceLink>
        implements CustomerServiceLinkService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerServiceLink createLink(CustomerServiceLink entity) {
        if (entity == null) {
            return null;
        }
        if (!this.save(entity)) {
            return null;
        }
        return entity;
    }

    @Override
    public Page<CustomerServiceLinkPageVo> pageLinks(Long current, Long size, String type, String url) {
        Page<CustomerServiceLink> page = new Page<>(current, size);
        QueryWrapper<CustomerServiceLink> q = new QueryWrapper<>();
        q.like(type != null && !type.isBlank(), "type", type);
        q.like(url != null && !url.isBlank(), "url", url);
        q.orderByDesc("create_at");

        Page<CustomerServiceLink> result = this.page(page, q);
        List<CustomerServiceLink> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }

        List<CustomerServiceLinkPageVo> voList = CustomerServiceLinkConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public List<CustomerServiceLink> listAllLinks() {
        QueryWrapper<CustomerServiceLink> q = new QueryWrapper<>();
        q.orderByDesc("create_at");
        return this.list(q);
    }
}
