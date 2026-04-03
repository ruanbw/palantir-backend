package com.centerser.backend.converter;

import com.centerser.backend.entity.job_posting.JobPosting;
import com.centerser.backend.entity.job_posting.dto.SaveJobPostingDto;
import com.centerser.backend.entity.job_posting.dto.UpdateJobPostingDto;
import com.centerser.backend.entity.job_posting.vo.JobPostingDetailVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPageVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPublicDetailVo;
import com.centerser.backend.entity.job_posting.vo.JobPostingPublicListVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 岗位发布转换器
 */
@Mapper
public interface JobPostingConverter {

    JobPostingConverter INSTANCE = Mappers.getMapper(JobPostingConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    JobPosting toEntity(SaveJobPostingDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    JobPosting toEntity(UpdateJobPostingDto dto);

    JobPostingDetailVo toDetailVo(JobPosting entity);

    JobPostingPageVo toPageVo(JobPosting entity);

    List<JobPostingPageVo> toPageVoList(List<JobPosting> list);

    @Mapping(target = "publishAt", source = "updateAt")
    JobPostingPublicListVo toPublicListVo(JobPosting entity);

    List<JobPostingPublicListVo> toPublicListVoList(List<JobPosting> list);

    @Mapping(target = "publishAt", source = "updateAt")
    JobPostingPublicDetailVo toPublicDetailVo(JobPosting entity);
}
