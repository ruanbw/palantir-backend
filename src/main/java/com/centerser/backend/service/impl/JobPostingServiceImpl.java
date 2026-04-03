package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.JobPostingConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.job_posting.JobPosting;
import com.centerser.backend.entity.job_posting.JobPostingStatus;
import com.centerser.backend.entity.job_posting.vo.JobPostingPageVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPublicDetailVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPublicListVo;
import com.centerser.backend.mapper.JobPostingMapper;
import com.centerser.backend.service.JobPostingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobPostingServiceImpl extends ServiceImpl<JobPostingMapper, JobPosting> implements JobPostingService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JobPosting createJobPosting(JobPosting entity) {
        if (entity == null) {
            return null;
        }
        LocalDateTime now = LocalDateTime.now();
        entity.setCreateAt(now);
        entity.setUpdateAt(now);
        if (entity.getHeadcount() == null) {
            entity.setHeadcount(1);
        }
        if (entity.getSortOrder() == null) {
            entity.setSortOrder(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(JobPostingStatus.DRAFT);
        }
        if (!this.save(entity)) {
            return null;
        }
        return entity;
    }

    @Override
    public Page<JobPostingPageVo> pageJobPostings(
            Long current,
            Long size,
            String title,
            JobPostingStatus status,
            String department) {
        Page<JobPosting> page = new Page<>(current, size);
        QueryWrapper<JobPosting> q = new QueryWrapper<>();
        q.like(title != null && !title.isBlank(), "title", title);
        q.eq(status != null, "status", status);
        q.like(department != null && !department.isBlank(), "department", department);
        q.orderByAsc("sort_order").orderByDesc("create_at");

        Page<JobPosting> result = this.page(page, q);
        List<JobPosting> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }
        List<JobPostingPageVo> voList = JobPostingConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public List<JobPostingPublicListVo> listPublishedPublic() {
        List<JobPosting> list = this.lambdaQuery()
                .eq(JobPosting::getStatus, JobPostingStatus.PUBLISHED)
                .orderByAsc(JobPosting::getSortOrder)
                .orderByDesc(JobPosting::getCreateAt)
                .list();
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        return JobPostingConverter.INSTANCE.toPublicListVoList(list);
    }

    @Override
    public JobPostingPublicDetailVo getPublishedPublicDetail(Long id) {
        if (id == null) {
            return null;
        }
        JobPosting row = this.lambdaQuery()
                .eq(JobPosting::getId, id)
                .eq(JobPosting::getStatus, JobPostingStatus.PUBLISHED)
                .one();
        if (row == null) {
            return null;
        }
        return JobPostingConverter.INSTANCE.toPublicDetailVo(row);
    }
}
