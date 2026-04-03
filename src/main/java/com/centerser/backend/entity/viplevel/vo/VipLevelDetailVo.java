package com.centerser.backend.entity.viplevel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * VIP等级详情VO
 */
@Data
@Schema(description = "VIP等级详情VO")
public class VipLevelDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "VIP等级标签")
    private String levelLabel;

    @Schema(description = "备注")
    private String remark;
}

