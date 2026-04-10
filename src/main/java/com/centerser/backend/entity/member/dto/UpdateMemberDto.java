package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新会员DTO
 */
@Data
@Schema(description = "更新会员DTO")
public class UpdateMemberDto {

    @NotNull(message = "会员ID不能为空")
    @Schema(description = "会员ID")
    private Long id;

    @Size(max = 32, message = "手机号长度不能超过32个字符")
    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "密码，不为空时重置密码")
    private String password;

    @Schema(description = "交易密码，不为空时重置交易密码")
    private String tradePassword;

    @Schema(description = "VIP等级ID（t_vip_level.id）")
    private Long vipLevel;

    @Schema(description = "归属代理账号（t_user.username）；传入则更新，不传则不改，传空字符串则清空")
    private String agentUsername;

    @Schema(description = "账号类型（test 测试 / formal 正式）；传入则更新，不传则不改")
    private String accountKind;

    @Schema(description = "信誉值（0-100）；传入则更新，不传则不改")
    private Integer reputation;

    @Size(max = 64, message = "提现网络长度不能超过64个字符")
    @Schema(description = "提现网络（传空或null表示清空）")
    private String withdrawNetwork;

    @Size(max = 32, message = "提现币种长度不能超过32个字符")
    @Schema(description = "提现币种（传空或null表示清空）")
    private String withdrawCurrency;

    @Size(max = 128, message = "提现地址长度不能超过128个字符")
    @Schema(description = "提现地址（传空或null表示清空）")
    private String withdrawAddress;
}
