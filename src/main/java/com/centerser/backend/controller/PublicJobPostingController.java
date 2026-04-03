package com.centerser.backend.controller;

import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.job_posting.vo.JobPostingPublicDetailVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPublicListVo;
import com.centerser.backend.service.JobPostingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 岗位发布公开接口（官网「加入我们」，仅已发布数据）
 */
@RestController
@RequestMapping("/public/job-postings")
@Tag(name = "加入我们-公开岗位", description = "官网展示的已发布岗位列表与详情（免登录）")
public class PublicJobPostingController {

    private final JobPostingService jobPostingService;

    public PublicJobPostingController(JobPostingService jobPostingService) {
        this.jobPostingService = jobPostingService;
    }

    @GetMapping
    @Operation(summary = "已发布岗位列表", description = "返回状态为已发布的岗位，供招聘页展示")
    public ApiResult<List<JobPostingPublicListVo>> listPublished() {
        return ApiResult.success(jobPostingService.listPublishedPublic());
    }

    @GetMapping("/{id}")
    @Operation(summary = "已发布岗位详情", description = "仅已发布岗位可访问")
    public ApiResult<JobPostingPublicDetailVo> getPublishedDetail(
            @Schema(description = "岗位ID", example = "1") @PathVariable("id") Long id) {
        JobPostingPublicDetailVo vo = jobPostingService.getPublishedPublicDetail(id);
        if (vo == null) {
            return ApiResult.error("岗位不存在或已下线");
        }
        return ApiResult.success(vo);
    }
}
