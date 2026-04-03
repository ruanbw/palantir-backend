package com.centerser.backend.entity.job_posting;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 岗位发布状态
 */
@Schema(description = "岗位发布状态")
public enum JobPostingStatus {

    @Schema(description = "草稿")
    DRAFT,

    @Schema(description = "已发布")
    PUBLISHED,

    @Schema(description = "已关闭")
    CLOSED
}
