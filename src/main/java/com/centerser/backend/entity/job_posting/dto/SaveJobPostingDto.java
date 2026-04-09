package com.centerser.backend.entity.job_posting.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增岗位 DTO
 */
@Data
@Schema(description = "新增岗位DTO")
public class SaveJobPostingDto {

    @NotBlank(message = "岗位名称不能为空")
    @Size(max = 128, message = "岗位名称长度不能超过128个字符")
    @Schema(description = "岗位名称", example = "Upload Applications")
    private String title;

    @Size(max = 64, message = "薪资范围长度不能超过64个字符")
    @Schema(description = "薪资范围", example = "$69,600-$120,000")
    private String salary;

    @Schema(description = "岗位内容")
    private String content;
}
