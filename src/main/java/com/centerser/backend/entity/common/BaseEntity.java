package com.centerser.backend.entity.common;

import lombok.Data;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.io.Serial;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

/**
 * 基础实体
 *
 * 对应原 `com.quotation.applet.entity.common.BaseEntity`，
 * 仅调整包名到 `com.centerser.backend.entity.common`。
 *
 * @author rbw
 * @since 2026-01-14
 */
@Data
public class BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 创建时间
     */
    private LocalDateTime createAt;

    /**
     * 更新时间
     */
    private LocalDateTime updateAt;
}

