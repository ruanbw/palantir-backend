package com.centerser.backend.entity.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品详情VO
 */
@Data
@Schema(description = "商品详情VO")
public class ProductDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品名")
    private String productName;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "预览图（相对路径）")
    private String previewImage;

    @Schema(description = "备注")
    private String remark;
}

