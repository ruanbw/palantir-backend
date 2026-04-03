package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.product.Product;
import com.centerser.backend.entity.product.vo.ProductPageVo;

import java.util.List;

public interface ProductService extends IService<Product> {

    /**
     * 创建商品
     *
     * @param product 商品实体
     * @return 创建成功的商品，失败返回 null
     */
    Product createProduct(Product product);

    /**
     * 分页查询商品列表
     *
     * @param current     当前页
     * @param size        每页条数
     * @param productName 商品名（模糊）
     * @param remark      备注（模糊）
     * @return 分页结果
     */
    Page<ProductPageVo> pageProducts(Long current, Long size, String productName, String remark);

    /**
     * 全部商品列表（不按分页截取），按创建时间倒序
     */
    List<ProductPageVo> listAllProducts();
}

