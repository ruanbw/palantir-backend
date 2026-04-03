package com.centerser.backend.entity.job_posting;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 岗位发布实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_job_posting")
@Schema(description = "岗位发布实体")
public class JobPosting extends BaseEntity {

    @Schema(description = "岗位名称", example = "高级 Java 开发工程师")
    private String title;

    @Schema(description = "部门", example = "研发中心")
    private String department;

    @Schema(description = "工作地点", example = "上海")
    private String location;

    @Schema(description = "用工形式")
    private EmploymentType employmentType;

    @Schema(description = "薪资范围描述", example = "25k-40k·14薪")
    private String salaryRange;

    @Schema(description = "招聘人数", example = "2")
    private Integer headcount;

    @Schema(description = "岗位职责与要求")
    private String description;

    @Schema(description = "排序(升序)", example = "0")
    private Integer sortOrder;

    @Schema(description = "发布状态")
    private JobPostingStatus status;

    @Schema(description = "投递联系邮箱", example = "hr@example.com")
    private String contactEmail;
}
