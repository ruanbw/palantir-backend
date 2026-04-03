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
}
