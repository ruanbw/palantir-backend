package com.centerser.backend.entity.job_posting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公开岗位详情（官网加入我们）
 */
@Data
@Schema(description = "公开岗位详情")
public class JobPostingPublicDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "岗位名称")
    private String title;

    @Schema(description = "薪资范围")
    private String salary;

    @Schema(description = "岗位内容")
    private String content;

    @Schema(description = "发布时间")
    private LocalDateTime publishAt;
}
