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
}

