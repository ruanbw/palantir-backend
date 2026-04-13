package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.ProductConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.product.Product;
import com.centerser.backend.entity.product.vo.ProductPageVo;
import com.centerser.backend.mapper.ProductMapper;
import com.centerser.backend.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Product createProduct(Product product) {
        if (product == null) {
            return null;
        }
        if (!this.save(product)) {
            return null;
        }
        return product;
    }

    @Override
    public Page<ProductPageVo> pageProducts(Long current, Long size, String productName, String remark) {
        Page<Product> page = new Page<>(current, size);
        QueryWrapper<Product> q = new QueryWrapper<>();
        q.like(productName != null && !productName.isBlank(), "product_name", productName);
        q.like(remark != null && !remark.isBlank(), "remark", remark);
        q.orderByDesc("create_at");

        Page<Product> result = this.page(page, q);
        List<Product> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }

        List<ProductPageVo> voList = ProductConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public List<ProductPageVo> listAllProducts() {
        List<Product> list =
                this.lambdaQuery().orderByDesc(Product::getCreateAt).last("LIMIT 20").list();
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        return ProductConverter.INSTANCE.toPageVoList(list);
    }
}

