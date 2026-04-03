package com.centerser.backend.converter;

import com.centerser.backend.entity.product.Product;
import com.centerser.backend.entity.product.dto.SaveProductDto;
import com.centerser.backend.entity.product.dto.UpdateProductDto;
import com.centerser.backend.entity.product.vo.ProductDetailVo;
import com.centerser.backend.entity.product.vo.ProductPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 商品转换器
 */
@Mapper
public interface ProductConverter {

    ProductConverter INSTANCE = Mappers.getMapper(ProductConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    Product toProduct(SaveProductDto dto);

    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    Product toProduct(UpdateProductDto dto);

    ProductDetailVo toDetailVo(Product entity);

    ProductPageVo toPageVo(Product entity);

    List<ProductPageVo> toPageVoList(List<Product> list);
}

