package com.centerser.backend.entity.job_posting;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用工形式
 */
@Schema(description = "用工形式")
public enum EmploymentType {

    @Schema(description = "全职")
    FULL_TIME,

    @Schema(description = "兼职")
    PART_TIME,

    @Schema(description = "实习")
    INTERN,

    @Schema(description = "合同/项目制")
    CONTRACT,

    @Schema(description = "其他")
    OTHER
}
