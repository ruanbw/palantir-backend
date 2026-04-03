package com.centerser.backend.entity.network_address.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 保存网络地址DTO
 */
@Data
@Schema(description = "保存网络地址DTO")
public class SaveNetworkAddressDto {

    @NotBlank(message = "network不能为空")
    @Size(max = 64, message = "network长度不能超过64个字符")
    @Schema(description = "网络名称/标识", example = "BSC")
    private String network;

    @NotBlank(message = "address不能为空")
    @Size(max = 512, message = "address长度不能超过512个字符")
    @Schema(description = "网络地址", example = "0x1234...abcd")
    private String address;
}

