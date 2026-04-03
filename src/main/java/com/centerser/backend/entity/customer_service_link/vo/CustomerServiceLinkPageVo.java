package com.centerser.backend.entity.customer_service_link.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客服链接分页VO
 */
@Data
@Schema(description = "客服链接分页VO")
public class CustomerServiceLinkPageVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "类型（指向的App：telegram/x/watch）")
    private String type;

    @Schema(description = "客服链接地址")
    private String url;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}

