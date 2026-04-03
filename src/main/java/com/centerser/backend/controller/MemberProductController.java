package com.centerser.backend.controller;

import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.product.vo.ProductPageVo;
import com.centerser.backend.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 会员端商品（前台，需登录）
 */
@RestController
@RequestMapping("/member/products")
@Tag(name = "会员商品", description = "会员浏览商品")
public class MemberProductController {

    private final ProductService productService;

    public MemberProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "全部商品列表", description = "获取系统中全部商品，按创建时间倒序")
    public ApiResult<List<ProductPageVo>> listAll() {
        return ApiResult.success(productService.listAllProducts());
    }
}
