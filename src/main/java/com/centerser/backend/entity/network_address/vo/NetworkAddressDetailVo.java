package com.centerser.backend.entity.network_address.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 网络地址详情VO
 */
@Data
@Schema(description = "网络地址详情VO")
public class NetworkAddressDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "网络名称/标识")
    private String network;

    @Schema(description = "网络地址")
    private String address;
}

