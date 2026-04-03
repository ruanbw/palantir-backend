
package com.centerser.backend.entity.permission;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限实体
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_permission")
public class Permission extends BaseEntity {

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 名称
     */
    private String name;

    /**
     * 代码
     */
    private String code;

    /**
     * 路径
     */
    private String path;

    /**
     * 组件
     */
    private String component;

    /**
     * 类型
     */
    private PermissionType type = PermissionType.menu;

    /**
     * 描述
     */
    private String description;

    /**
     * 重定向
     */
    private String redirect;

    /**
     * 排序
     */
    @TableField(value = "`order`")
    private Integer order;

    /**
     * 标题
     */
    private String title;

    /**
     * 固定标签
     */
    private Boolean affixTab;

    /**
     * 无基本布局
     */
    private Boolean noBasicLayout;

    /**
     * 菜单可见禁用
     */
    private Boolean menuVisibleWithForbidden;

    /**
     * 激活图标
     */
    private String activeIcon;

    /**
     * 激活路径
     */
    private String activePath;

    /**
     * 固定标签排序
     */
    private Integer affixTabOrder;

    /**
     * 权限
     */
    private String authority;

    /**
     * 徽章
     */
    private String badge;

    /**
     * 徽章类型
     */
    private BadgeType badgeType = BadgeType.normal;

    /**
     * 徽章变体
     */
    private BadgeVariants badgeVariants = BadgeVariants.success;

    /**
     * 全路径键
     */
    private Boolean fullPathKey;

    /**
     * 隐藏子菜单
     */
    private Boolean hideChildrenInMenu;

    /**
     * 隐藏面包屑
     */
    private Boolean hideInBreadcrumb;

    /**
     * 隐藏菜单
     */
    private Boolean hideInMenu;

    /**
     * 隐藏标签
     */
    private Boolean hideInTab;

    /**
     * 图标
     */
    private String icon;

    /**
     * iframe源
     */
    private String iframeSrc;

    /**
     * 忽略访问
     */
    private Boolean ignoreAccess;

    /**
     * 保持活跃
     */
    private Boolean keepAlive;

    /**
     * 链接
     */
    private String link;

    /**
     * 最大打开标签数
     */
    private Integer maxNumOfOpenTab;

    /**
     * 在新窗口打开
     */
    private Boolean openInNewWindow;

    /**
     * 查询
     */
    private String query;
}
