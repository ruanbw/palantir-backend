package com.palantir.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.palantir.backend.entity.announcement.Announcement;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {
}
