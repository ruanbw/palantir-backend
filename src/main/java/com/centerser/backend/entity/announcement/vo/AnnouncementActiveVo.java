package com.centerser.backend.entity.announcement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "前台活跃公告响应VO")
public class AnnouncementActiveVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "公告标题")
    private String title;

    @Schema(description = "公告内容(富文本HTML)")
    private String content;
}
