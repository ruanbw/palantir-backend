package com.centerser.backend.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 保存商品DTO
 */
@Data
@Schema(description = "保存商品DTO")
public class SaveProductDto {

    @NotBlank(message = "商品名不能为空")
    @Size(max = 128, message = "商品名长度不能超过128个字符")
    @Schema(description = "商品名", example = "保温杯")
    private String productName;

    @NotNull(message = "价格不能为空")
    @Schema(description = "价格", example = "199.00")
    private BigDecimal price;

    @NotBlank(message = "预览图不能为空")
    @Size(max = 255, message = "预览图路径长度不能超过255个字符")
    @Schema(description = "预览图（相对路径）", example = "/upload/2026/01/14/xxx.jpg")
    private String previewImage;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    @Schema(description = "备注", example = "限时促销")
    private String remark;
}

