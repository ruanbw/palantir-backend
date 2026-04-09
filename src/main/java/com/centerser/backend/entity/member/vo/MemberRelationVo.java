package com.centerser.backend.entity.member.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员上下级关系VO
 */
@Data
@Schema(description = "会员上下级关系VO")
public class MemberRelationVo {

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "可用余额")
    private BigDecimal availableBalance;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "归属代理登录名")
    private String agentUsername;

    @Schema(description = "关系类型：parent-上级，child-下级")
    private String relationType;

    @Schema(description = "关系类型描述")
    private String relationTypeDesc;
}
