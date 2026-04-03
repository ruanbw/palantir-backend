package com.centerser.backend.entity.dict.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新字典类型DTO
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Data
@Schema(description = "更新字典类型DTO")
public class UpdateDictDto {

    @NotNull(message = "ID不能为空")
    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Size(max = 64, message = "字典编码长度不能超过64个字符")
    @Schema(description = "字典编码", example = "config_type")
    private String dictCode;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    @Schema(description = "备注", example = "配置类型")
    private String remark;
}
