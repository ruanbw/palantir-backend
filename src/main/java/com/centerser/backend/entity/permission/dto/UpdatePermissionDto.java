package com.centerser.backend.entity.permission.dto;

import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;

import com.centerser.backend.entity.permission.PermissionType;
import com.centerser.backend.entity.permission.BadgeType;
import com.centerser.backend.entity.permission.BadgeVariants;

/**
 * 更新权限请求实体
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Schema(description = "更新权限请求实体")
@Data
public class UpdatePermissionDto {
    @Schema(description = "ID")
    private Long id;
    @Schema(description = "父级ID")
    private Long parentId;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "代码")
    private String code;
    @Schema(description = "路径")
    private String path;
    @Schema(description = "组件")
    private String component;
    @Schema(description = "类型")
    private PermissionType type;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "重定向")
    private String redirect;
    @Schema(description = "排序")
    private Integer order;
    @Schema(description = "标题")
    private String title;
    @Schema(description = "固定标签")
    private Boolean affixTab;
    @Schema(description = "无基本布局")
    private Boolean noBasicLayout;
    @Schema(description = "菜单可见禁用")
    private Boolean menuVisibleWithForbidden;
    @Schema(description = "激活图标")
    private String activeIcon;
    @Schema(description = "激活路径")
    private String activePath;
    @Schema(description = "固定标签排序")
    private Integer affixTabOrder;
    @Schema(description = "权限")
    private String authority;
    @Schema(description = "徽章")
    private String badge;
    @Schema(description = "徽章类型")
    private BadgeType badgeType;
    @Schema(description = "徽章变体")
    private BadgeVariants badgeVariants;
    @Schema(description = "全路径键")
    private Boolean fullPathKey;
    @Schema(description = "隐藏子菜单")
    private Boolean hideChildrenInMenu;
    @Schema(description = "隐藏面包屑")
    private Boolean hideInBreadcrumb;
    @Schema(description = "隐藏菜单")
    private Boolean hideInMenu;
    @Schema(description = "隐藏标签")
    private Boolean hideInTab;
    @Schema(description = "图标")
    private String icon;
    @Schema(description = "iframe源")
    private String iframeSrc;
    @Schema(description = "忽略访问")
    private Boolean ignoreAccess;
    @Schema(description = "保持活跃")
    private Boolean keepAlive;
    @Schema(description = "链接")
    private String link;
    @Schema(description = "最大打开标签数")
    private Integer maxNumOfOpenTab;
    @Schema(description = "在新窗口打开")
    private Boolean openInNewWindow;
    @Schema(description = "查询")
    private String query;
}
