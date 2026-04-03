package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member_recharge_address_change_request.MemberRechargeAddressChangeApplyResult;
import com.centerser.backend.entity.member_recharge_address_change_request.MemberRechargeAddressChangeRequest;
import com.centerser.backend.entity.member_recharge_address_change_request.dto.UpdateMemberRechargeAddressChangeRequestDto;
import com.centerser.backend.entity.member_recharge_address_change_request.vo.MemberRechargeAddressChangeRequestPageVo;

import java.time.LocalDateTime;

/**
 * 会员充值地址变更申请
 */
public interface MemberRechargeAddressChangeRequestService extends IService<MemberRechargeAddressChangeRequest> {

    /**
     * 会员提交申请（归属代理、会员 id 从当前会员资料解析）
     */
    MemberRechargeAddressChangeApplyResult applyByMember(Long memberId, String applyNetwork);

    /**
     * 后台分页查询（含会员、代理展示信息）
     */
    Page<MemberRechargeAddressChangeRequestPageVo> pageForAdmin(
            Long current,
            Long size,
            Long memberId,
            String keyword,
            String agentUsername,
            String applyNetwork,
            LocalDateTime createAtStart,
            LocalDateTime createAtEnd,
            boolean markRead);

    /**
     * 后台编辑（仅允许编辑 adminNetwork/adminAddress）
     */
    boolean updateAdminFields(Long id, UpdateMemberRechargeAddressChangeRequestDto dto);

    /**
     * 后台尚未填写充值网络与充值地址的申请条数（两项均为 null 或空串）
     */
    long countAdminNetworkAndAddressBlank();
}
