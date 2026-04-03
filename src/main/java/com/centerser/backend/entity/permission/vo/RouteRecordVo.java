package com.centerser.backend.entity.permission.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

import com.centerser.backend.entity.permission.PermissionType;

/**
 * 路由记录
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Schema(description = "路由记录")
@Data
public class RouteRecordVo {
    @Schema(description = "路由名称")
    private String name;
    @Schema(description = "路由路径")
    private String path;
    @Schema(description = "组件路径")
    private String component;
    @Schema(description = "重定向路径")
    private String redirect;
    @Schema(description = "路由元数据")
    private RouteMetaVo meta;
    @Schema(description = "权限类型")
    private PermissionType type;
    @Schema(description = "子路由列表")
    private List<RouteRecordVo> children = new ArrayList<>();
}
