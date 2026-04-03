package com.centerser.backend.entity.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户简单信息 VO（用于列表关联展示）
 *
 * @author rbw
 * @since 2026-03-12
 */
@Data
@Schema(description = "用户简单信息VO")
public class UserSimpleVo {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickName;
}

