package com.centerser.backend.entity.dictvalue.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 字典项分页响应VO
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Data
@Schema(description = "字典项分页响应VO")
public class DictValuePageVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "字典类型ID")
    private Long dictId;

    @Schema(description = "显示名称")
    private String dictLabel;

    @Schema(description = "存储值")
    private String dictValue;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
