package com.centerser.backend.entity.job_posting.vo;

import com.centerser.backend.entity.job_posting.EmploymentType;
import com.centerser.backend.entity.job_posting.JobPostingStatus;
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

    @Schema(description = "排序(升序)")
    private Integer sortOrder;

    @Schema(description = "发布状态")
    private JobPostingStatus status;

    @Schema(description = "投递联系邮箱")
    private String contactEmail;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
