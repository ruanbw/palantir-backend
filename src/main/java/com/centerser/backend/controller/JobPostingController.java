package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.JobPostingConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.job_posting.JobPosting;
import com.centerser.backend.entity.job_posting.JobPostingStatus;
import com.centerser.backend.entity.job_posting.dto.SaveJobPostingDto;
import com.centerser.backend.entity.job_posting.dto.UpdateJobPostingDto;
import com.centerser.backend.entity.job_posting.vo.JobPostingDetailVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPageVo;
import com.centerser.backend.service.JobPostingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 岗位发布（管理端）
 */
@RestController
@RequestMapping("/job-postings")
@Tag(name = "加入我们-岗位发布", description = "岗位发布CRUD（后台）")
public class JobPostingController {

    private final JobPostingService jobPostingService;

    public JobPostingController(JobPostingService jobPostingService) {
        this.jobPostingService = jobPostingService;
    }

    @PostMapping
    @Operation(summary = "创建岗位", description = "新增一条岗位信息")
    @OperationLogAnnotation(module = "岗位发布", type = "CREATE", description = "创建岗位")
    public ApiResult<JobPostingDetailVo> create(@Valid @RequestBody SaveJobPostingDto dto) {
        JobPosting entity = JobPostingConverter.INSTANCE.toEntity(dto);
        JobPosting created = jobPostingService.createJobPosting(entity);
        if (created == null) {
            return ApiResult.error("创建失败");
        }
        return ApiResult.success("创建成功", JobPostingConverter.INSTANCE.toDetailVo(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "岗位详情", description = "根据ID获取岗位详情（含草稿/关闭）")
    @OperationLogAnnotation(module = "岗位发布", type = "QUERY", description = "岗位详情")
    public ApiResult<JobPostingDetailVo> getById(
            @Schema(description = "岗位ID", example = "1") @PathVariable("id") Long id) {
        JobPosting entity = jobPostingService.getById(id);
        if (entity == null) {
            return ApiResult.error("岗位不存在");
        }
        return ApiResult.success(JobPostingConverter.INSTANCE.toDetailVo(entity));
    }

    @GetMapping
    @Operation(summary = "分页查询岗位", description = "支持按标题、状态、部门筛选")
    @OperationLogAnnotation(module = "岗位发布", type = "QUERY", description = "分页查询岗位")
    public ApiResult<Page<JobPostingPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "岗位名称（模糊）") @RequestParam(name = "title", required = false) String title,
            @Schema(description = "发布状态") @RequestParam(name = "status", required = false) JobPostingStatus status,
            @Schema(description = "部门（模糊）") @RequestParam(name = "department", required = false) String department) {
        Page<JobPostingPageVo> pageVo =
                jobPostingService.pageJobPostings(current, size, title, status, department);
        return ApiResult.success(pageVo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新岗位", description = "更新岗位信息")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "岗位发布", type = "UPDATE", description = "更新岗位")
    public ApiResult<JobPostingDetailVo> update(
            @Schema(description = "岗位ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateJobPostingDto dto) {
        JobPosting existing = jobPostingService.getById(id);
        if (existing == null) {
            return ApiResult.error("岗位不存在");
        }
        JobPosting entity = JobPostingConverter.INSTANCE.toEntity(dto);
        entity.setId(id);
        entity.setCreateAt(existing.getCreateAt());
        entity.setUpdateAt(LocalDateTime.now());
        if (!jobPostingService.updateById(entity)) {
            return ApiResult.error("更新失败");
        }
        JobPosting updated = jobPostingService.getById(id);
        return ApiResult.success("更新成功", JobPostingConverter.INSTANCE.toDetailVo(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除岗位", description = "根据ID删除")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "岗位发布", type = "DELETE", description = "删除岗位")
    public ApiResult<Void> delete(
            @Schema(description = "岗位ID", example = "1") @PathVariable("id") Long id) {
        JobPosting existing = jobPostingService.getById(id);
        if (existing == null) {
            return ApiResult.error("岗位不存在");
        }
        if (!jobPostingService.removeById(id)) {
            return ApiResult.error("删除失败");
        }
        return ApiResult.success("删除成功");
    }
}
