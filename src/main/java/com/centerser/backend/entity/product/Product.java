package com.centerser.backend.entity.product;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_product")
@Schema(description = "商品实体")
public class Product extends BaseEntity {

    @Schema(description = "商品名", example = "保温杯")
    private String productName;

    @Schema(description = "价格", example = "199.00")
    private BigDecimal price;

    @Schema(description = "预览图（相对路径）", example = "/upload/2026/01/14/xxx.jpg")
    private String previewImage;

    @Schema(description = "备注", example = "限时促销")
    private String remark;
}

