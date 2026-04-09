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

    @Schema(description = "会员ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "会员状态：pending 不可登录，normal 可登录")
    private String status;

    @Schema(description = "账号类型（test 测试 / formal 正式）")
    private String accountKind;

    @Schema(description = "VIP等级ID")
    private Long vipLevel;

    @Schema(description = "可用余额")
    private BigDecimal availableBalance;

    @Schema(description = "总可用余额（availableBalance + taskCommission）")
    private BigDecimal totalAvailableBalance;

    @Schema(description = "任务佣金")
    private BigDecimal taskCommission;

    @Schema(description = "下级佣金")
    private BigDecimal downlineCommission;

    @Schema(description = "累计充值金额")
    private BigDecimal depositAmount;

    @Schema(description = "累计提现金额")
    private BigDecimal withdrawalAmount;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginAt;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "归属代理（系统用户ID）")
    private Long agentUserId;

    @Schema(description = "归属代理登录名")
    private String agentUsername;

    @Schema(description = "上级会员ID")
    private Long parentMemberId;

    @Schema(description = "上级会员账号")
    private String parentMemberUsername;

    @Schema(description = "关系类型：parent-上级，child-下级，self-自己")
    private String relationType;

    @Schema(description = "关系类型描述")
    private String relationTypeDesc;

    @Schema(description = "直接下级数量")
    private Integer directChildrenCount;
}
