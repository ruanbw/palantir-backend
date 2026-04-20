package com.centerser.backend.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.centerser.backend.entity.announcement.vo.AnnouncementActiveVo;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/public/announcements")
@Tag(name = "公告-公开接口", description = "前台获取活跃公告（免登录）")
public class PublicAnnouncementController {

    private final AnnouncementService announcementService;

    public PublicAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping("/active")
    @SaIgnore
    @Operation(summary = "获取当前生效的公告列表")
    public ApiResult<List<AnnouncementActiveVo>> getActiveAnnouncements() {
        return ApiResult.success(announcementService.getActiveAnnouncements());
    }
}
