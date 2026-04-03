package com.centerser.backend.entity.member_withdraw_config_request;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 会员提现钱包设置申请
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_withdraw_config_request")
public class MemberWithdrawConfigRequest extends BaseEntity {

    /**
     * 归属代理（系统用户 t_user.id）
     */
    @TableField("agent_user_id")
    private Long agentUserId;

    /**
     * 申请会员（t_member.id）
     */
    @TableField("member_id")
    private Long memberId;

    /**
     * 申请提现网络
     */
    @TableField("apply_network")
    private String applyNetwork;

    /**
     * 申请提现币种
     */
    @TableField("apply_currency")
    private String applyCurrency;

    /**
     * 申请提现地址
     */
    @TableField("apply_address")
    private String applyAddress;

    /**
     * 状态：pending / approved / rejected
     */
    private String status;

    /**
     * 审核时间
     */
    @TableField("review_at")
    private LocalDateTime reviewAt;

    /**
     * 后台已读时间（待办徽标：pending 且未读计入）
     */
    @TableField("admin_read_at")
    private LocalDateTime adminReadAt;
}
