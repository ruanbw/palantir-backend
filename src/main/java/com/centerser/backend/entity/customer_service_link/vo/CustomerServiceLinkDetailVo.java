package com.centerser.backend.entity.customer_service_link.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 客服链接详情VO
 */
@Data
@Schema(description = "客服链接详情VO")
public class CustomerServiceLinkDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "类型（指向的App：telegram/x/watch）")
    private String type;

    @Schema(description = "客服链接地址")
    private String url;
}

