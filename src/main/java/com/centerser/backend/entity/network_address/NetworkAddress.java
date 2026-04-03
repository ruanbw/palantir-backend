package com.centerser.backend.entity.network_address;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 网络地址实体
 *
 * 字段：id, network, address
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_network_address")
@Schema(description = "网络地址实体")
public class NetworkAddress extends BaseEntity {

    @Schema(description = "网络名称/标识", example = "BSC")
    private String network;

    @Schema(description = "网络地址", example = "0x1234...abcd")
    private String address;
}

