package com.centerser.backend.entity.viplevel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新VIP等级DTO
 */
@Data
@Schema(description = "更新VIP等级DTO")
public class UpdateVipLevelDto {

    @NotNull(message = "ID不能为空")
    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Size(max = 64, message = "VIP等级标签长度不能超过64个字符")
    @Schema(description = "VIP等级标签", example = "V1")
    private String levelLabel;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    @Schema(description = "备注", example = "普通会员")
    private String remark;
}

