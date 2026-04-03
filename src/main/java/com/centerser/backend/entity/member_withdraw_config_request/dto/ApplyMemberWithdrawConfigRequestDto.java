package com.centerser.backend.entity.member_withdraw_config_request.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 会员提交提现钱包设置申请
 */
@Data
@Schema(description = "提现钱包设置申请（会员端）")
public class ApplyMemberWithdrawConfigRequestDto {

    @NotBlank(message = "提现网络不能为空")
    @Size(max = 64, message = "提现网络长度不能超过64")
    @Schema(description = "申请提现网络")
    private String applyNetwork;

    @NotBlank(message = "提现币种不能为空")
    @Size(max = 32, message = "提现币种长度不能超过32")
    @Schema(description = "申请提现币种")
    private String applyCurrency;

    @NotBlank(message = "提现地址不能为空")
    @Size(max = 128, message = "提现地址长度不能超过128")
    @Schema(description = "申请提现地址")
    private String applyAddress;
}
