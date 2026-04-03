package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 前台会员注册DTO
 */
@Data
@Schema(description = "前台会员注册DTO")
public class MemberRegisterDto {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 64, message = "用户名长度不能超过64个字符")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码")
    private String password;

    @Size(max = 32, message = "手机号长度不能超过32个字符")
    @Schema(description = "手机号")
    private String mobile;

    @NotBlank(message = "邀请码不能为空")
    @Size(max = 64, message = "邀请码长度不能超过64个字符")
    @Schema(description = "邀请码")
    private String invitationCode;
}
