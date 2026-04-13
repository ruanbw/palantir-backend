package com.centerser.backend.entity.member.vo;

import com.centerser.backend.entity.viplevel.vo.VipLevelDetailVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员详情VO
 */
@Data
@Schema(description = "会员详情VO")
public class MemberDetailVo {
    @Schema(description = "会员ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "会员状态：pending 不可登录，normal 可登录")
    private String status;

    @Schema(description = "是否禁止会员主动提现")
    private Boolean withdrawForbidden;

    @Schema(description = "是否禁止会员任务（创建优化）")
    private Boolean taskForbidden;

    @Schema(description = "账号类型（test 测试 / formal 正式）")
    private String accountKind;

    @Schema(description = "充值网络")
    private String rechargeNetwork;

    @Schema(description = "充值地址")
    private String rechargeAddress;

    @Schema(description = "提现网络")
    private String withdrawNetwork;

    @Schema(description = "提现地址")
    private String withdrawAddress;

    @Schema(description = "提现币种")
    private String withdrawCurrency;

    @Schema(description = "当前会员待审核的钱包设置申请数量")
    private Long pendingWithdrawConfigRequestCount;

    @Schema(description = "最新待审核钱包设置申请的提现网络")
    private String pendingWithdrawConfigRequestNetwork;

    @Schema(description = "最新待审核钱包设置申请的提现币种")
    private String pendingWithdrawConfigRequestCurrency;

    @Schema(description = "最新待审核钱包设置申请的提现地址")
    private String pendingWithdrawConfigRequestAddress;

    @Schema(description = "最新待审核钱包设置申请时间")
    private LocalDateTime pendingWithdrawConfigRequestCreateAt;

    @Schema(description = "VIP等级ID（t_vip_level.id）")
    private Long vipLevel;

    @Schema(description = "VIP等级详情（根据 vipLevel 回填，无匹配记录时为 null）")
    private VipLevelDetailVo vipLevelDetail;

    @Schema(description = "可用余额")
    private BigDecimal availableBalance;

    @Schema(description = "总可用余额（availableBalance + taskCommission）")
    private BigDecimal totalAvailableBalance;

    @Schema(description = "今日收益（优化收益）")
    private BigDecimal todayProfit;

    @Schema(description = "总利润（历史优化利润累加）")
    private BigDecimal totalProfit;

    @Schema(description = "冻结余额")
    private BigDecimal frozenAmount;

    @Schema(description = "任务佣金")
    private BigDecimal taskCommission;

    @Schema(description = "下级佣金")
    private BigDecimal downlineCommission;

    @Schema(description = "累计充值金额")
    private BigDecimal depositAmount;

    @Schema(description = "充值次数")
    private Integer numberDeposits;

    @Schema(description = "累计提现金额")
    private BigDecimal withdrawalAmount;

    @Schema(description = "提现次数")
    private Integer numberWithdrawals;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginAt;

    @Schema(description = "最近签到时间")
    private LocalDateTime checkInAt;

    @Schema(description = "最后登录IP")
    private String ip;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;

    @Schema(description = "归属代理（系统用户ID）")
    private Long agentUserId;

    @Schema(description = "归属代理登录名（系统用户 username）")
    private String agentUsername;

    @Schema(description = "上级会员ID（邀请人）")
    private Long parentMemberId;

    @Schema(description = "上级会员账号（邀请人username）")
    private String parentMemberUsername;

    // ====================== 任务情况 ======================

    @Schema(description = "信誉值（0-100，默认 100）")
    private Integer reputation;

    @Schema(description = "当前周期已完成任务数")
    private Integer completedTasks;

    @Schema(description = "当前等级对应的任务总数（从 PublicConfig 按 VipLevel.tier 计算，无档位时为 0）")
    private Long totalTasks;

    @Schema(description = "任务进度百分比（保留两位小数，无任务总数时为 0.00）")
    private String taskProgressPercent;

    // ====================== 连单信息 ======================

    @Schema(description = "连单槽位 1 标识")
    private String chain1;

    @Schema(description = "连单槽位 1 金额")
    private BigDecimal chain1Amount;

    @Schema(description = "连单槽位 2 标识")
    private String chain2;

    @Schema(description = "连单槽位 2 金额")
    private BigDecimal chain2Amount;

    @Schema(description = "连单槽位 3 标识")
    private String chain3;

    @Schema(description = "连单槽位 3 金额")
    private BigDecimal chain3Amount;

    @Schema(description = "组合次数")
    private Integer comboCount;

    @Schema(description = "连单版本：new 新版 / old 旧版 / null 未设置")
    private String chainVersion;
}
