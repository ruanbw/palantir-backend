package com.centerser.backend.entity.dictvalue.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 字典项下拉选项VO（用于 GET /dict-values/options?dictCode=xxx）
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Data
@Schema(description = "字典项下拉选项")
public class DictOptionVo {

    @Schema(description = "显示文本", example = "表单")
    private String label;

    @Schema(description = "存储值", example = "form")
    private String value;
}
