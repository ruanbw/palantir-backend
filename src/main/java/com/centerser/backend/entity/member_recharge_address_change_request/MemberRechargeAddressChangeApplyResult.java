package com.centerser.backend.entity.member_recharge_address_change_request;

import lombok.Value;

/**
 * 会员提交充值地址变更申请的结果
 */
@Value
public class MemberRechargeAddressChangeApplyResult {

    /**
     * 失败原因；成功时为 null
     */
    String errorMessage;

    /**
     * 新建申请记录主键；失败时为 null
     */
    Long requestId;

    public boolean isSuccess() {
        return errorMessage == null;
    }

    public static MemberRechargeAddressChangeApplyResult ok(Long requestId) {
        return new MemberRechargeAddressChangeApplyResult(null, requestId);
    }

    public static MemberRechargeAddressChangeApplyResult fail(String message) {
        return new MemberRechargeAddressChangeApplyResult(message, null);
    }
}
