package com.centerser.backend.entity.optimization;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优化记录实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_optimization_record")
@Schema(description = "优化记录实体")
public class OptimizationRecord extends BaseEntity {

    @Schema(description = "会员ID")
    @TableField("member_id")
    private Long memberId;

    @Schema(description = "商品ID")
    @TableField("product_id")
    private Long productId;

    @Schema(description = "商品名称")
    @TableField("product_name")
    private String productName;

    @Schema(description = "商品价格")
    @TableField("product_price")
    private BigDecimal productPrice;

    @Schema(description = "商品图片")
    @TableField("product_image")
    private String productImage;

    @Schema(description = "利润金额")
    private BigDecimal profit;

    @Schema(description = "佣金比例(%)")
    @TableField("commission_rate")
    private BigDecimal commissionRate;

    @Schema(description = "状态: submitted-已提交, completed-已完成")
    private String status;

    @Schema(description = "操作前余额")
    @TableField("old_balance")
    private BigDecimal oldBalance;

    @Schema(description = "操作后余额")
    @TableField("new_balance")
    private BigDecimal newBalance;

    @Schema(description = "提交时间")
    @TableField("submit_at")
    private LocalDateTime submitAt;

    @Schema(description = "完成时间")
    @TableField("complete_at")
    private LocalDateTime completeAt;

    @Schema(description = "记录类型: normal-普通优化, chain_bonus-连单赠送")
    @TableField("record_type")
    private String recordType;
}
