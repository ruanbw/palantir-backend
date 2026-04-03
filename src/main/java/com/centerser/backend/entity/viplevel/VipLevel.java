package com.centerser.backend.entity.viplevel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * VIP等级实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_vip_level")
@Schema(description = "VIP等级实体")
public class VipLevel extends BaseEntity {

    @Schema(description = "VIP等级标签", example = "V1")
    private String levelLabel;

    @Schema(description = "备注", example = "普通会员")
    private String remark;

    /**
     * 公共配置档位键，对应 PublicConfig 中的 lv1/lv2/lv3/lv4/s1/s2/s3/s4，
     * 用于从全局配置中查找该等级对应的任务总数、佣金比例等参数。
     * 不填则视为无档位绑定。
     */
    @Schema(description = "公共配置档位键（lv1/lv2/lv3/lv4/s1/s2/s3/s4），用于关联 PublicConfig 中对应任务配置")
    private String tier;
}

