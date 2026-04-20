package com.centerser.backend.entity.announcement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "更新公告DTO")
public class UpdateAnnouncementDto {

    @Size(max = 200, message = "公告标题长度不能超过200个字符")
    @Schema(description = "公告标题")
    private String title;

    @Schema(description = "公告内容(富文本HTML)")
    private String content;

    @Schema(description = "状态: 0=草稿, 1=已发布")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd['T'][' ']HH:mm:ss")
    @Schema(description = "生效时间")
    private LocalDateTime startAt;

    @JsonFormat(pattern = "yyyy-MM-dd['T'][' ']HH:mm:ss")
    @Schema(description = "过期时间")
    private LocalDateTime endAt;
}
