package com.centerser.backend.entity.user.vo;

import com.centerser.backend.entity.user.UserStatus;
import com.centerser.backend.entity.user.UserType;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户分页响应实体
 * @author rbw
 * @since 2026-01-14
 */
@Schema(description = "用户分页响应实体")
@Data
@Builder
public class UserPageVo {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long id;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 头像
     */
    @Schema(description = "头像")
    private String avatar;

    /**
     * 真实姓名
     */
    @Schema(description = "真实姓名")
    private String nickName;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    private String mobile;

    /**
     * 用户状态
     */
    @Schema(description = "用户状态")
    private UserStatus status;

    /**
     * 用户类型
     */
    @Schema(description = "用户类型：system/agent")
    private UserType type;

    /**
     * 备注
     */
    @Schema(description = "描述")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateAt;

    /**
     * 权限码列表（代理用户使用）
     */
    @Schema(description = "权限码列表")
    private List<String> permissionCodes;
}
