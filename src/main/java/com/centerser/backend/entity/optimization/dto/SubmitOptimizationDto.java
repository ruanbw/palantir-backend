package com.centerser.backend.entity.optimization.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提交优化请求DTO
 */
@Data
@Schema(description = "提交优化请求DTO")
public class SubmitOptimizationDto {

    @NotNull(message = "优化记录ID不能为空")
    @Schema(description = "优化记录ID")
    private Long optimizationId;
}
