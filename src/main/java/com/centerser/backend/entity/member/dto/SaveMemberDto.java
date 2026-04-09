package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台新增会员DTO
 */
@Data
@Schema(description = "后台新增会员DTO")
public class SaveMemberDto {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 64, message = "用户名长度不能超过64个字符")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码")
    private String password;

    @Schema(description = "交易密码（可选；不为空则设置/重置）")
    private String tradePassword;

    @Size(max = 32, message = "手机号长度不能超过32个字符")
    @Schema(description = "手机号")
    private String mobile;

    @Size(max = 64, message = "邀请人会员账号长度不能超过64个字符")
    @Schema(description = "邀请人会员账号（上级会员username，可选）")
    private String inviterMemberUsername;

    @Schema(description = "归属代理账号（t_user.username，可选；不传则默认为admin）")
    private String agentUsername;

    @Schema(description = "VIP等级ID（t_vip_level.id）")
    private Long vipLevel;

    @Schema(description = "账号类型（test 测试 / formal 正式）；不传则默认为正式")
    private String accountKind;
}
