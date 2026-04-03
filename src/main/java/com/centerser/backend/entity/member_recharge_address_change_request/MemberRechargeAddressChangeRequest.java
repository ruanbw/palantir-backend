package com.centerser.backend.entity.member_recharge_address_change_request;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 会员充值地址变更申请
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_recharge_address_change_request")
public class MemberRechargeAddressChangeRequest extends BaseEntity {

    /**
     * 归属代理（系统用户 t_user.id），与 {@link com.centerser.backend.entity.member.Member#agentUserId} 含义一致
     */
    private Long agentUserId;

    /**
     * 申请会员（t_member.id）
     */
    private Long memberId;

    /**
     * 前台申请网络
     */
    private String applyNetwork;

    /**
     * 后台设置网络（核销/确认后填写，可为空）
     */
    private String adminNetwork;

    /**
     * 后台设置充值地址（核销/确认后填写，可为空）
     */
    private String adminAddress;

    /**
     * 后台已读时间（待办徽标：后台网络/地址未填且未读计入）
     */
    private LocalDateTime adminReadAt;
}
