package com.centerser.backend.entity.customer_service_link;

import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客服链接实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_customer_service_link")
@Schema(description = "客服链接实体")
public class CustomerServiceLink extends BaseEntity {

    @Schema(description = "类型（指向的App：telegram/x/watch）", example = "telegram")
    private String type;

    @Schema(description = "客服链接地址", example = "https://t.me/xxx")
    private String url;
}

