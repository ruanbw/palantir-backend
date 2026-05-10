package com.centerser.backend.entity.viplevel;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * VIP等级枚举
 * <p>
 * VIP等级由后端实体类维护，不暴露任何接口，不写到数据库
 * VIP1 对应 lv1，VIP2 对应 lv2，以此类推
 */
@Getter
@Schema(description = "VIP等级枚举")
public enum VipLevelEnum {

    VIP1(1L, "V1", "普通会员", "lv1"),
    VIP2(2L, "V2", "白银会员", "lv2"),
    VIP3(3L, "V3", "白金会员", "lv3"),
    VIP4(4L, "V4", "皇冠会员", "lv4");

    /**
     * VIP等级ID（与数据库中历史t_vip_level.id保持一致）
     */
    private final Long id;

    /**
     * VIP等级标签（如V1, V2）
     */
    private final String levelLabel;

    /**
     * VIP等级备注/名称
     */
    private final String remark;

    /**
     * 公共配置档位键，对应PublicConfig中的lv1/lv2/lv3/lv4
     * 用于从全局配置中查找该等级对应的任务总数、佣金比例等参数
     */
    private final String tier;

    VipLevelEnum(Long id, String levelLabel, String remark, String tier) {
        this.id = id;
        this.levelLabel = levelLabel;
        this.remark = remark;
        this.tier = tier;
    }

    /**
     * 根据ID获取VIP等级枚举
     *
     * @param id VIP等级ID
     * @return VIP等级枚举，未找到返回null
     */
    public static VipLevelEnum getById(Long id) {
        if (id == null) {
            return null;
        }
        for (VipLevelEnum level : values()) {
            if (level.getId().equals(id)) {
                return level;
            }
        }
        return null;
    }

    /**
     * 根据档位键获取VIP等级枚举
     *
     * @param tier 档位键（lv1/lv2/lv3/lv4）
     * @return VIP等级枚举，未找到返回null
     */
    public static VipLevelEnum getByTier(String tier) {
        if (tier == null || tier.isBlank()) {
            return null;
        }
        for (VipLevelEnum level : values()) {
            if (level.getTier().equalsIgnoreCase(tier)) {
                return level;
            }
        }
        return null;
    }

    /**
     * 获取所有VIP等级列表
     *
     * @return VIP等级枚举列表
     */
    public static List<VipLevelEnum> getAll() {
        return Arrays.asList(values());
    }

    /**
     * 判断VIP等级ID是否有效
     *
     * @param id VIP等级ID
     * @return 是否有效
     */
    public static boolean isValid(Long id) {
        return getById(id) != null;
    }

    /**
     * 获取默认VIP等级（VIP1）
     *
     * @return VIP1枚举
     */
    public static VipLevelEnum getDefault() {
        return VIP1;
    }
}
