package com.centerser.backend.entity.user.vo;

import java.util.List;

import com.centerser.backend.entity.permission.vo.RouteRecordVo;

// import com.centerser.backend.entity.permission.vo.RouteRecordVo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户权限响应实体
 * @author rbw
 * @since 2026-01-14
 */
@Schema(description = "用户权限响应实体")
@Data
public class UserPermissionVo {

    /**
     * 权限代码列表
     */
    @Schema(description = "权限代码列表")
    private List<String> codes;

    /**
     * 路由信息列表
     */
    @Schema(description = "路由信息列表")
    private List<RouteRecordVo> routes;
}
