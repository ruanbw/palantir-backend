package com.centerser.backend.entity.announcement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "公告详情响应VO")
public class AnnouncementDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "公告标题")
    private String title;

    @Schema(description = "公告内容(富文本HTML)")
    private String content;

    @Schema(description = "状态: 0=草稿, 1=已发布")
    private Integer status;

    @Schema(description = "生效时间")
    private LocalDateTime startAt;

    @Schema(description = "过期时间")
    private LocalDateTime endAt;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
