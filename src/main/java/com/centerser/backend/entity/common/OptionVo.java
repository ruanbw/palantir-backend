package com.centerser.backend.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 下拉选项响应体
 *
 * @author rbw
 * @since 2026-01-29
 */
@Data
@Schema(description = "下拉选项")
public class OptionVo {

    @Schema(description = "显示文本", example = "example.com")
    private String label;

    @Schema(description = "对应值（一般为ID）", example = "1")
    private Long value;
}

