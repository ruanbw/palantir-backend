package com.centerser.backend.entity.dictvalue.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新字典项DTO
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Data
@Schema(description = "更新字典项DTO")
public class UpdateDictValueDto {

    @NotNull(message = "ID不能为空")
    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "字典类型ID", example = "1")
    private Long dictId;

    @Size(max = 128, message = "显示名称长度不能超过128个字符")
    @Schema(description = "显示名称", example = "表单")
    private String dictLabel;

    @Size(max = 128, message = "存储值长度不能超过128个字符")
    @Schema(description = "存储值", example = "form")
    private String dictValue;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    @Schema(description = "备注", example = "表单配置")
    private String remark;
}
