package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.job_posting.JobPosting;
import com.centerser.backend.entity.job_posting.JobPostingStatus;
import com.centerser.backend.entity.job_posting.vo.JobPostingPageVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPublicDetailVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPublicListVo;

import java.util.List;

/**
 * 岗位发布服务
 */
public interface JobPostingService extends IService<JobPosting> {

    /**
     * 创建岗位
     *
     * @param entity 实体（含业务字段）
     * @return 创建成功后的实体，失败返回 null
     */
    JobPosting createJobPosting(JobPosting entity);

    /**
     * 管理端分页
     */
    Page<JobPostingPageVo> pageJobPostings(
            Long current,
            Long size,
            String title,
            JobPostingStatus status,
            String department);

    /**
     * 官网：已发布岗位列表（排序：sort_order 升序，再 create_at 降序）
     */
    List<JobPostingPublicListVo> listPublishedPublic();

    /**
     * 官网：已发布岗位详情
     *
     * @param id 岗位ID
     * @return 非 PUBLISHED 返回 null
     */
    JobPostingPublicDetailVo getPublishedPublicDetail(Long id);
}
