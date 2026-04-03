package com.centerser.backend.entity.dict.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 字典类型详情响应VO
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Data
@Schema(description = "字典类型详情响应VO")
public class DictDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "字典编码")
    private String dictCode;

    @Schema(description = "备注")
    private String remark;
}
