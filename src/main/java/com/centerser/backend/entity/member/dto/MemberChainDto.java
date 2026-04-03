package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 设置会员连单 DTO
 */
@Data
@Schema(description = "设置会员连单 DTO")
public class MemberChainDto {

    @Schema(description = "连单槽位 1 标识（单号、商品名等）")
    private String chain1;

    @Schema(description = "连单槽位 1 金额（负数表示卡负金额）")
    private BigDecimal chain1Amount;

    @Schema(description = "连单槽位 2 标识")
    private String chain2;

    @Schema(description = "连单槽位 2 金额")
    private BigDecimal chain2Amount;

    @Schema(description = "连单槽位 3 标识")
    private String chain3;

    @Schema(description = "连单槽位 3 金额")
    private BigDecimal chain3Amount;

    @Schema(description = "连单版本：new 新版 / old 旧版", allowableValues = {"new", "old"})
    private String chainVersion;
}
