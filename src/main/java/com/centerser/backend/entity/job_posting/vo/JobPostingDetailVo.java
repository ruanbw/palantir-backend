package com.centerser.backend.entity.job_posting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 岗位详情 VO（管理端）
 */
@Data
@Schema(description = "岗位详情VO")
public class JobPostingDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "岗位名称")
    private String title;

    @Schema(description = "薪资范围")
    private String salary;

    @Schema(description = "岗位内容")
    private String content;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
