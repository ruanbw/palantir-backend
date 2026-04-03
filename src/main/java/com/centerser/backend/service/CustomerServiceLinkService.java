package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.customer_service_link.CustomerServiceLink;
import com.centerser.backend.entity.customer_service_link.vo.CustomerServiceLinkPageVo;

import java.util.List;

public interface CustomerServiceLinkService extends IService<CustomerServiceLink> {

    /**
     * 创建客服链接
     *
     * @param entity 实体
     * @return 创建成功返回实体，失败返回 null
     */
    CustomerServiceLink createLink(CustomerServiceLink entity);

    /**
     * 分页查询客服链接
     *
     * @param current 当前页
     * @param size    每页条数
     * @param type    类型（精确，可选）
     * @param url     链接地址（模糊，可选）
     * @return 分页结果
     */
    Page<CustomerServiceLinkPageVo> pageLinks(Long current, Long size, String type, String url);

    /**
     * 查询全部客服链接（无需分页）
     */
    List<CustomerServiceLink> listAllLinks();
}
