package com.centerser.backend.entity.permission.vo;

import lombok.Data;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import com.centerser.backend.entity.permission.PermissionType;
import com.centerser.backend.entity.permission.BadgeType;
import com.centerser.backend.entity.permission.BadgeVariants;

/**
 * 权限树
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Data
@Schema(description = "权限树")
public class PermissionTreeVo {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 父级ID
     */
    @Schema(description = "父级ID")
    private Long parentId;

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 代码
     */
    @Schema(description = "代码")
    private String code;

    /**
     * 路径
     */
    @Schema(description = "路径")
    private String path;

    /**
     * 组件
     */
    @Schema(description = "组件")
    private String component;

    /**
     * 类型
     */
    @Schema(description = "类型")
    private PermissionType type;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;

    /**
     * 重定向
     */
    @Schema(description = "重定向")
    private String redirect;

    /**
     * 排序
     */
    @Schema(description = "排序")
    private Integer order;

    /**
     * 标题
     */
    @Schema(description = "标题")
    private String title;

    /**
     * 固定标签
     */
    @Schema(description = "固定标签")
    private Boolean affixTab;

    /**
     * 无基本布局
     */
    @Schema(description = "无基本布局")
    private Boolean noBasicLayout;

    /**
     * 菜单可见禁用
     */
    @Schema(description = "菜单可见禁用")
    private Boolean menuVisibleWithForbidden;

    /**
     * 激活图标
     */
    @Schema(description = "激活图标")
    private String activeIcon;

    /**
     * 激活路径
     */
    @Schema(description = "激活路径")
    private String activePath;

    /**
     * 固定标签排序
     */
    @Schema(description = "固定标签排序")
    private Integer affixTabOrder;

    /**
     * 权限
     */
    @Schema(description = "权限")
    private String authority;

    /**
     * 徽章
     */
    @Schema(description = "徽章")
    private String badge;

    /**
     * 徽章类型
     */
    @Schema(description = "徽章类型")
    private BadgeType badgeType;

    /**
     * 徽章变体
     */
    @Schema(description = "徽章变体")
    private BadgeVariants badgeVariants;

    /**
     * 全路径键
     */
    @Schema(description = "全路径键")
    private Boolean fullPathKey;

    /**
     * 隐藏子菜单
     */
    @Schema(description = "隐藏子菜单")
    private Boolean hideChildrenInMenu;

    /**
     * 隐藏面包屑
     */
    @Schema(description = "隐藏面包屑")
    private Boolean hideInBreadcrumb;

    /**
     * 隐藏菜单
     */
    @Schema(description = "隐藏菜单")
    private Boolean hideInMenu;

    /**
     * 隐藏标签
     */
    @Schema(description = "隐藏标签")
    private Boolean hideInTab;

    /**
     * 图标
     */
    @Schema(description = "图标")
    private String icon;

    /**
     * iframe源
     */
    @Schema(description = "iframe源")
    private String iframeSrc;

    /**
     * 忽略访问
     */
    @Schema(description = "忽略访问")
    private Boolean ignoreAccess;

    /**
     * 保持活跃
     */
    @Schema(description = "保持活跃")
    private Boolean keepAlive;

    /**
     * 链接
     */
    @Schema(description = "链接")
    private String link;

    /**
     * 最大打开标签数
     */
    @Schema(description = "最大打开标签数")
    private Integer maxNumOfOpenTab;

    /**
     * 在新窗口打开
     */
    @Schema(description = "在新窗口打开")
    private Boolean openInNewWindow;

    /**
     * 查询
     */
    @Schema(description = "查询")
    private String query;

    /**
     * 子权限
     */
    @Schema(description = "子权限")
    private List<PermissionTreeVo> children;
}
