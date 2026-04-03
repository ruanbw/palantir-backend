package com.centerser.backend.entity.customer_service_link.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 保存客服链接DTO
 */
@Data
@Schema(description = "保存客服链接DTO")
public class SaveCustomerServiceLinkDto {

    @NotBlank(message = "类型不能为空")
    @Size(max = 32, message = "类型长度不能超过32个字符")
    @Schema(description = "类型（指向的App：telegram/x/watch）", example = "telegram")
    private String type;

    @NotBlank(message = "客服链接地址不能为空")
    @Size(max = 512, message = "客服链接地址长度不能超过512个字符")
    @Schema(description = "客服链接地址", example = "https://t.me/xxx")
    private String url;
}

