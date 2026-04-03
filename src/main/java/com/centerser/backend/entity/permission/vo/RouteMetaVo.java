package com.centerser.backend.entity.permission.vo;

import java.util.List;

import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;

import com.centerser.backend.entity.permission.BadgeType;
import com.centerser.backend.entity.permission.BadgeVariants;

/**
 * 路由元数据
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Schema(description = "路由元数据")
@Data
public class RouteMetaVo {
    @Schema(description = "标题")
    private String title;
    @Schema(description = "图标")
    private String icon;
    @Schema(description = "排序")
    private Integer order;
    @Schema(description = "是否固定")
    private Boolean affix;
    @Schema(description = "激活图标")
    private String activeIcon;
    @Schema(description = "当前激活菜单")
    private String currentActiveMenu;
    @Schema(description = "徽章")
    private String badge;
    @Schema(description = "徽章类型")
    private BadgeType badgeType;
    @Schema(description = "徽章变体")
    private BadgeVariants badgeVariants;
    @Schema(description = "链接")
    private String link;
    @Schema(description = "忽略访问控制")
    private Boolean ignoreAccess;
    @Schema(description = "保持活跃")
    private Boolean keepAlive;
    @Schema(description = "在菜单中隐藏子项")
    private Boolean hideChildrenInMenu;
    @Schema(description = "隐藏面包屑")
    private Boolean hideInBreadcrumb;
    @Schema(description = "在菜单中隐藏")
    private Boolean hideInMenu;
    @Schema(description = "隐藏标签")
    private Boolean hideInTab;
    @Schema(description = "携带参数")
    private Boolean carryParam;
    @Schema(description = "权限列表")
    private List<String> authority;
    @Schema(description = "禁止时菜单可见")
    private Boolean menuVisibleWithForbidden;
    @Schema(description = "iframe源")
    private String iframeSrc;
}
