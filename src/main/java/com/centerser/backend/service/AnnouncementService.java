package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.announcement.Announcement;
import com.centerser.backend.entity.announcement.vo.AnnouncementActiveVo;
import com.centerser.backend.entity.announcement.vo.AnnouncementPageVo;
import com.centerser.backend.entity.common.Page;

import java.util.List;

public interface AnnouncementService extends IService<Announcement> {

    Page<AnnouncementPageVo> pageAnnouncement(Long current, Long size, Integer status);

    List<AnnouncementActiveVo> getActiveAnnouncements();
}
