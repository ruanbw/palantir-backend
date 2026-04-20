package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.AnnouncementConverter;
import com.centerser.backend.entity.announcement.Announcement;
import com.centerser.backend.entity.announcement.vo.AnnouncementActiveVo;
import com.centerser.backend.entity.announcement.vo.AnnouncementPageVo;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.mapper.AnnouncementMapper;
import com.centerser.backend.service.AnnouncementService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Override
    public Page<AnnouncementPageVo> pageAnnouncement(Long current, Long size, Integer status) {
        Page<Announcement> page = new Page<>(current, size);
        QueryWrapper<Announcement> q = new QueryWrapper<>();
        q.eq(status != null, "status", status);
        q.orderByDesc("create_at");
        Page<Announcement> result = this.page(page, q);
        List<Announcement> records = result.getRecords();
        if (records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }
        List<AnnouncementPageVo> voList = AnnouncementConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public List<AnnouncementActiveVo> getActiveAnnouncements() {
        LocalDateTime now = LocalDateTime.now();
        QueryWrapper<Announcement> q = new QueryWrapper<>();
        q.eq("status", 1);
        q.le("start_at", now);
        q.and(wrapper -> wrapper.isNull("end_at").or().ge("end_at", now));
        q.orderByDesc("start_at");
        List<Announcement> list = this.list(q);
        return AnnouncementConverter.INSTANCE.toActiveVoList(list);
    }
}
