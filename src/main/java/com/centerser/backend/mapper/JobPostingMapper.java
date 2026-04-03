package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.job_posting.JobPosting;
import org.apache.ibatis.annotations.Mapper;

/**
 * 岗位发布 Mapper
 */
@Mapper
public interface JobPostingMapper extends BaseMapper<JobPosting> {
}
