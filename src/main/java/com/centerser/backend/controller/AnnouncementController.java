package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.AnnouncementConverter;
import com.centerser.backend.entity.announcement.Announcement;
import com.centerser.backend.entity.announcement.dto.SaveAnnouncementDto;
import com.centerser.backend.entity.announcement.dto.UpdateAnnouncementDto;
import com.centerser.backend.entity.announcement.vo.AnnouncementDetailVo;
import com.centerser.backend.entity.announcement.vo.AnnouncementPageVo;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/announcements")
@Tag(name = "公告管理", description = "公告CRUD相关接口")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @PostMapping
    @Operation(summary = "创建公告")
    @OperationLogAnnotation(module = "公告管理", type = "CREATE", description = "创建公告")
    public ApiResult<AnnouncementDetailVo> create(@Valid @RequestBody SaveAnnouncementDto dto) {
        Announcement announcement = AnnouncementConverter.INSTANCE.toAnnouncement(dto);
        if (!announcementService.save(announcement)) {
            return ApiResult.error("创建失败");
        }
        return ApiResult.success("创建成功", AnnouncementConverter.INSTANCE.toDetailVo(announcement));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取公告详情")
    @OperationLogAnnotation(module = "公告管理", type = "QUERY", description = "获取公告详情")
    public ApiResult<AnnouncementDetailVo> getById(
            @Schema(description = "公告ID", example = "1") @PathVariable("id") Long id) {
        Announcement announcement = announcementService.getById(id);
        if (announcement == null) {
            return ApiResult.error("公告不存在");
        }
        return ApiResult.success(AnnouncementConverter.INSTANCE.toDetailVo(announcement));
    }

    @GetMapping
    @Operation(summary = "分页查询公告列表")
    @OperationLogAnnotation(module = "公告管理", type = "QUERY", description = "分页查询公告列表")
    public ApiResult<Page<AnnouncementPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "状态: 0=草稿, 1=已发布") @RequestParam(name = "status", required = false) Integer status) {
        Page<AnnouncementPageVo> pageVo = announcementService.pageAnnouncement(current, size, status);
        return ApiResult.success(pageVo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新公告")
    @OperationLogAnnotation(module = "公告管理", type = "UPDATE", description = "更新公告")
    public ApiResult<AnnouncementDetailVo> update(
            @Schema(description = "公告ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateAnnouncementDto dto) {
        Announcement existing = announcementService.getById(id);
        if (existing == null) {
            return ApiResult.error("公告不存在");
        }
        Announcement announcement = AnnouncementConverter.INSTANCE.toAnnouncement(dto);
        announcement.setId(id);
        if (!announcementService.updateById(announcement)) {
            return ApiResult.error("更新失败");
        }
        announcement = announcementService.getById(id);
        return ApiResult.success("更新成功", AnnouncementConverter.INSTANCE.toDetailVo(announcement));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除公告")
    @OperationLogAnnotation(module = "公告管理", type = "DELETE", description = "删除公告")
    public ApiResult<Void> delete(
            @Schema(description = "公告ID", example = "1") @PathVariable("id") Long id) {
        Announcement existing = announcementService.getById(id);
        if (existing == null) {
            return ApiResult.error("公告不存在");
        }
        if (!announcementService.removeById(id)) {
            return ApiResult.error("删除失败");
        }
        return ApiResult.success("删除成功");
    }
}
