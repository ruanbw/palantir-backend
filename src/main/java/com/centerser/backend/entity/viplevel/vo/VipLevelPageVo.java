package com.centerser.backend.entity.viplevel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * VIP等级分页VO
 */
@Data
@Schema(description = "VIP等级分页VO")
public class VipLevelPageVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "VIP等级标签")
    private String levelLabel;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "公共配置档位键（lv1/lv2/lv3/lv4/s1/s2/s3/s4）")
    private String tier;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}

