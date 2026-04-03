package com.centerser.backend.entity.job_posting.vo;

import com.centerser.backend.entity.job_posting.EmploymentType;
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

    @Schema(description = "部门")
    private String department;

    @Schema(description = "工作地点")
    private String location;

    @Schema(description = "用工形式")
    private EmploymentType employmentType;

    @Schema(description = "薪资范围描述")
    private String salaryRange;

    @Schema(description = "招聘人数")
    private Integer headcount;

    @Schema(description = "岗位职责与要求")
    private String description;

    @Schema(description = "投递联系邮箱")
    private String contactEmail;

    @Schema(description = "发布时间(取更新时间)")
    private LocalDateTime publishAt;
}
