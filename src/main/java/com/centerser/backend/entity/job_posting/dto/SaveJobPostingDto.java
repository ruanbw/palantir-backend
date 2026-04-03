package com.centerser.backend.entity.job_posting.dto;

import com.centerser.backend.entity.job_posting.EmploymentType;
import com.centerser.backend.entity.job_posting.JobPostingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    @Schema(description = "岗位名称", example = "高级 Java 开发工程师")
    private String title;

    @Size(max = 64, message = "部门长度不能超过64个字符")
    @Schema(description = "部门", example = "研发中心")
    private String department;

    @Size(max = 128, message = "工作地点长度不能超过128个字符")
    @Schema(description = "工作地点", example = "上海")
    private String location;

    @NotNull(message = "用工形式不能为空")
    @Schema(description = "用工形式")
    private EmploymentType employmentType;

    @Size(max = 64, message = "薪资范围长度不能超过64个字符")
    @Schema(description = "薪资范围描述", example = "25k-40k·14薪")
    private String salaryRange;

    @Min(value = 1, message = "招聘人数至少为1")
    @Schema(description = "招聘人数", example = "2")
    private Integer headcount;

    @NotBlank(message = "岗位职责与要求不能为空")
    @Schema(description = "岗位职责与要求")
    private String description;

    @Schema(description = "排序(升序)，默认0", example = "0")
    private Integer sortOrder;

    @Schema(description = "发布状态，默认草稿")
    private JobPostingStatus status;

    @Size(max = 128, message = "联系邮箱长度不能超过128个字符")
    @Schema(description = "投递联系邮箱", example = "hr@example.com")
    private String contactEmail;
}
