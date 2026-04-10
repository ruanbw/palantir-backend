package com.centerser.backend.entity.optimization.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优化记录VO
 */
@Data
@Schema(description = "优化记录VO")
public class OptimizationRecordVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品价格")
    private BigDecimal productPrice;

    @Schema(description = "商品图片")
    private String productImage;

    @Schema(description = "利润金额")
    private BigDecimal profit;

    @Schema(description = "佣金比例(%)")
    private BigDecimal commissionRate;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "操作前余额")
    private BigDecimal oldBalance;

    @Schema(description = "操作后余额")
    private BigDecimal newBalance;

    @Schema(description = "提交时间")
    private LocalDateTime submitAt;

    @Schema(description = "完成时间")
    private LocalDateTime completeAt;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;
}
