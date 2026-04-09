package com.centerser.backend.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.ProductConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.product.Product;
import com.centerser.backend.entity.product.dto.SaveProductDto;
import com.centerser.backend.entity.product.dto.UpdateProductDto;
import com.centerser.backend.entity.product.vo.ProductDetailVo;
import com.centerser.backend.entity.product.vo.ProductPageVo;
import com.centerser.backend.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品Controller
 */
@RestController
@RequestMapping("/products")
@Tag(name = "商品管理", description = "商品CRUD相关接口")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @Operation(summary = "创建商品", description = "创建新商品")
    @OperationLogAnnotation(module = "商品管理", type = "CREATE", description = "创建新商品")
    public ApiResult<ProductDetailVo> create(@Valid @RequestBody SaveProductDto dto) {
        Product entity = ProductConverter.INSTANCE.toProduct(dto);
        Product created = productService.createProduct(entity);
        if (created == null) {
            return ApiResult.error("创建失败");
        }
        return ApiResult.success("创建成功", ProductConverter.INSTANCE.toDetailVo(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取商品详情", description = "根据ID获取商品详情")
    @OperationLogAnnotation(module = "商品管理", type = "QUERY", description = "根据ID获取商品详情")
    public ApiResult<ProductDetailVo> getById(
            @Schema(description = "商品ID", example = "1") @PathVariable("id") Long id) {
        Product entity = productService.getById(id);
        if (entity == null) {
            return ApiResult.error("商品不存在");
        }
        return ApiResult.success(ProductConverter.INSTANCE.toDetailVo(entity));
    }

    @GetMapping
    @Operation(summary = "分页查询商品列表", description = "分页查询商品列表（支持按商品名/备注模糊筛选）")
    @OperationLogAnnotation(module = "商品管理", type = "QUERY", description = "分页查询商品列表")
    public ApiResult<Page<ProductPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "商品名（模糊）") @RequestParam(name = "productName", required = false) String productName,
            @Schema(description = "备注（模糊）") @RequestParam(name = "remark", required = false) String remark) {
        Page<ProductPageVo> pageVo = productService.pageProducts(current, size, productName, remark);
        return ApiResult.success(pageVo);
    }

    @SaIgnore
    @GetMapping("/all")
    @Operation(summary = "获取所有商品", description = "获取所有商品列表（不分页）")
    @OperationLogAnnotation(module = "商品管理", type = "QUERY", description = "获取所有商品列表")
    public ApiResult<List<ProductPageVo>> listAll() {
        List<ProductPageVo> list = productService.listAllProducts();
        return ApiResult.success(list);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新商品", description = "更新商品信息")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "商品管理", type = "UPDATE", description = "更新商品信息")
    public ApiResult<ProductDetailVo> update(
            @Schema(description = "商品ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateProductDto dto) {
        dto.setId(id);
        Product existing = productService.getById(id);
        if (existing == null) {
            return ApiResult.error("商品不存在");
        }
        Product entity = ProductConverter.INSTANCE.toProduct(dto);
        entity.setId(id);
        if (!productService.updateById(entity)) {
            return ApiResult.error("更新失败");
        }
        Product updated = productService.getById(id);
        return ApiResult.success("更新成功", ProductConverter.INSTANCE.toDetailVo(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品", description = "根据ID删除商品")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "商品管理", type = "DELETE", description = "根据ID删除商品")
    public ApiResult<Void> delete(
            @Schema(description = "商品ID", example = "1") @PathVariable("id") Long id) {
        Product existing = productService.getById(id);
        if (existing == null) {
            return ApiResult.error("商品不存在");
        }
        if (!productService.removeById(id)) {
            return ApiResult.error("删除失败");
        }
        return ApiResult.success("删除成功");
    }
}

