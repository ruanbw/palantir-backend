package com.centerser.backend.converter;

import com.centerser.backend.entity.announcement.Announcement;
import com.centerser.backend.entity.announcement.dto.SaveAnnouncementDto;
import com.centerser.backend.entity.announcement.dto.UpdateAnnouncementDto;
import com.centerser.backend.entity.announcement.vo.AnnouncementActiveVo;
import com.centerser.backend.entity.announcement.vo.AnnouncementDetailVo;
import com.centerser.backend.entity.announcement.vo.AnnouncementPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface AnnouncementConverter {

    AnnouncementConverter INSTANCE = Mappers.getMapper(AnnouncementConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    Announcement toAnnouncement(SaveAnnouncementDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    Announcement toAnnouncement(UpdateAnnouncementDto dto);

    AnnouncementDetailVo toDetailVo(Announcement announcement);

    List<AnnouncementPageVo> toPageVoList(List<Announcement> list);

    List<AnnouncementActiveVo> toActiveVoList(List<Announcement> list);
}
