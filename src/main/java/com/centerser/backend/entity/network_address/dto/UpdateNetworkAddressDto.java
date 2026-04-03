package com.centerser.backend.entity.network_address.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新网络地址DTO
 */
@Data
@Schema(description = "更新网络地址DTO")
public class UpdateNetworkAddressDto {

    @NotNull(message = "ID不能为空")
    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Size(max = 64, message = "network长度不能超过64个字符")
    @Schema(description = "网络名称/标识", example = "BSC")
    private String network;

    @Size(max = 512, message = "address长度不能超过512个字符")
    @Schema(description = "网络地址", example = "0x1234...abcd")
    private String address;
}

