package com.centerser.backend.entity.announcement;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_announcement")
@Schema(description = "公告实体")
public class Announcement {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "公告标题")
    private String title;

    @Schema(description = "公告内容(富文本HTML)")
    private String content;

    @Schema(description = "状态: 0=草稿, 1=已发布")
    private Integer status;

    @TableField("start_at")
    @Schema(description = "生效时间")
    private LocalDateTime startAt;

    @TableField("end_at")
    @Schema(description = "过期时间")
    private LocalDateTime endAt;

    @TableField("create_at")
    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @TableField("update_at")
    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
