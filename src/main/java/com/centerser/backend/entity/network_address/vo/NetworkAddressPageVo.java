package com.centerser.backend.entity.network_address.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 网络地址分页VO
 */
@Data
@Schema(description = "网络地址分页VO")
public class NetworkAddressPageVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "网络名称/标识")
    private String network;

    @Schema(description = "网络地址")
    private String address;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}

