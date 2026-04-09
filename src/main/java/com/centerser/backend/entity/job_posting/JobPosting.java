package com.centerser.backend.entity.job_posting;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 岗位实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_job_posting")
@Schema(description = "岗位实体")
public class JobPosting extends BaseEntity {

    @Schema(description = "岗位名称", example = "Upload Applications")
    private String title;

    @Schema(description = "薪资范围", example = "$69,600-$120,000")
    private String salary;

    @Schema(description = "岗位内容", example = "职位描述内容")
    private String content;
}
