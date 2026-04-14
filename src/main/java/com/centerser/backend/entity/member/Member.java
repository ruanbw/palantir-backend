package com.centerser.backend.entity.member;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member")
public class Member extends BaseEntity {

    private String username;

    private String password;

    /**
     * 交易密码（BCrypt 加盐存储）
     */
    @TableField("trade_password")
    private String tradePassword;

    private String mobile;

    /**
     * 充值网络
     */
    private String rechargeNetwork;

    /**
     * 充值地址
     */
    private String rechargeAddress;

    /**
     * 提现网络
     */
    private String withdrawNetwork;

    /**
     * 提现地址
     */
    private String withdrawAddress;

    /**
     * 提现币种
     */
    private String withdrawCurrency;

    /**
     * 会员状态：pending 不可登录；normal 可登录
     */
    private String status;

    /**
     * 是否禁止会员主动提现
     */
    @TableField("withdraw_forbidden")
    private Boolean withdrawForbidden;

    /**
     * 是否禁止会员任务（创建优化）
     */
    @TableField("task_forbidden")
    private Boolean taskForbidden;

    /**
     * 账号类型：test 测试；formal 正式
     */
    @TableField("account_kind")
    private String accountKind;

    private Long vipLevel;

    private BigDecimal availableBalance;

    /**
     * 冻结余额
     */
    private BigDecimal frozenAmount;

    /**
     * 连单冻结余额（new版负金额连单时使用）
     */
    @TableField("chain_frozen_amount")
    private BigDecimal chainFrozenAmount;

    private BigDecimal taskCommission;

    private BigDecimal downlineCommission;

    private BigDecimal depositAmount;

    private Integer numberDeposits;

    private BigDecimal withdrawalAmount;

    private Integer numberWithdrawals;

    private LocalDateTime lastLoginAt;

    /**
     * 最近签到时间
     */
    @TableField("check_in_at")
    private LocalDateTime checkInAt;

    private String ip;

    /**
     * 归属代理（系统用户 t_user.id）
     */
    @TableField("agent_user_id")
    private Long agentUserId;

    /**
     * 上级会员ID（邀请人）
     */
    @TableField("parent_member_id")
    private Long parentMemberId;

    /**
     * 信誉值（默认 100；范围 0-100）
     */
    private Integer reputation;

    /**
     * 当前周期已完成任务数
     */
    @TableField("completed_tasks")
    private Integer completedTasks;

    /**
     * 已完成任务组数（历史累计完成多少组任务）
     */
    @TableField("completed_task_groups")
    private Integer completedTaskGroups;

    /**
     * 连单槽位 1（第 N 单的单号/标识）
     */
    @TableField("chain1")
    private String chain1;

    /**
     * 连单槽位 1 金额
     */
    @TableField("chain1_amount")
    private BigDecimal chain1Amount;

    /**
     * 连单槽位 2
     */
    @TableField("chain2")
    private String chain2;

    /**
     * 连单槽位 2 金额
     */
    @TableField("chain2_amount")
    private BigDecimal chain2Amount;

    /**
     * 连单槽位 3
     */
    @TableField("chain3")
    private String chain3;

    /**
     * 连单槽位 3 金额
     */
    @TableField("chain3_amount")
    private BigDecimal chain3Amount;

    /**
     * 组合次数（连单要执行的重复规则次数）
     */
    @TableField("combo_count")
    private Integer comboCount;

    /**
     * 连单版本：new 新版；old 旧版；null 未设置
     */
    @TableField("chain_version")
    private String chainVersion;
}
